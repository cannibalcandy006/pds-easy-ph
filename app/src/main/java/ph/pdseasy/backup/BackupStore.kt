package ph.pdseasy.backup

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import ph.pdseasy.data.ProfileRepository
import ph.pdseasy.data.StoredProfile
import ph.pdseasy.model.Profile
import java.io.Closeable
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.security.DigestInputStream
import java.security.DigestOutputStream
import java.security.MessageDigest
import java.util.UUID
import javax.crypto.SecretKey

data class PhotoIssue(val profileId: String, val profileName: String, val tooLarge: Boolean)

/** [sha256] is of the whole file, to check what the storage location kept. */
class Written(val profiles: Int, val sha256: ByteArray)

enum class Match { NEW, IDENTICAL, DIFFERENT }

data class RestoreItem(val id: String, val name: String, val updatedAt: Long, val hasPhoto: Boolean, val match: Match)

data class RestoreResult(val added: List<String>, val skipped: List<String>)

private class PhotoInfo(val size: Int, val sha256: String)
private class Entry(val profile: Profile, val updatedAt: Long, val photo: Int?)
private class Manifest(val createdAt: Long, val entries: List<Entry>, val photos: List<PhotoInfo>)

/** A backup that has passed every check. It holds a private, still encrypted, copy of the file until closed. */
class OpenBackup internal constructor(
    internal val file: File,
    internal val key: SecretKey,
    val sha256: ByteArray,
    val createdAt: Long,
    val items: List<RestoreItem>,
    internal val content: Any,
) : Closeable {
    override fun close() {
        file.delete()
    }
}

/**
 * Makes and restores backups. Backup only reads. Restore only inserts: it never updates or deletes a profile
 * that is already there. All calls block on file and key work, so use a background dispatcher.
 */
class BackupStore(
    private val repository: ProfileRepository,
    private val filesDir: File,
    private val cacheDir: File,
    private val now: () -> Long = System::currentTimeMillis,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    private val restoring = Mutex()
    private val photos get() = File(filesDir, "photos").apply { mkdirs() }
    private val journal get() = File(filesDir, JOURNAL)

    /** Profiles whose photo cannot go into a backup. */
    suspend fun photoIssues(): List<PhotoIssue> = repository.allForBackup().mapNotNull { issue(it.profile) }

    private fun issue(p: Profile): PhotoIssue? {
        val file = File(photos, p.photoPath ?: return null)
        return when {
            !file.isFile -> PhotoIssue(p.id, p.profileName, tooLarge = false)
            file.length() > MAX_PHOTO -> PhotoIssue(p.id, p.profileName, tooLarge = true)
            else -> null
        }
    }

    /**
     * Writes all profiles to [out], which the caller closes. Nothing readable is written anywhere else.
     * [leaveOut] lists the profiles the user agreed to back up without their photo.
     */
    suspend fun write(out: OutputStream, password: String, appVersion: Int, leaveOut: Set<String> = emptySet()): Written {
        require(BackupContainer.isLongEnough(password)) { "Password too short" }
        val stored = repository.allForBackup()
        val files = mutableListOf<File>()
        val infos = mutableListOf<PhotoInfo>()
        val profiles = JSONArray()
        stored.forEach { (profile, updatedAt) ->
            val problem = issue(profile)
            if (problem != null && profile.id !in leaveOut) throw BackupException(Problem.PHOTO)
            var index: Int? = null
            val name = profile.photoPath
            if (name != null && problem == null) {
                val file = File(photos, name)
                val bytes = file.readBytes()
                index = files.size
                files += file
                infos += PhotoInfo(bytes.size, hex(digest().digest(bytes)))
            }
            val json = profile.toJson().put("updatedAt", updatedAt)
            if (index != null) json.put("photo", index)
            profiles.put(json)
        }
        val manifest = JSONObject()
            .put("payloadVersion", PAYLOAD_VERSION)
            .put("databaseVersion", DATABASE_VERSION)
            .put("appVersion", appVersion)
            .put("createdAt", now())
            .put("profiles", profiles)
            .put("photos", JSONArray().apply {
                infos.forEach { put(JSONObject().put("size", it.size).put("sha256", it.sha256)) }
            })
            .toString().toByteArray(Charsets.UTF_8)
        if (manifest.size > MAX_MANIFEST || manifest.size + infos.sumOf { it.size.toLong() } > MAX_FILE - MARGIN) {
            throw BackupException(Problem.TOO_LARGE)
        }

        val sha = digest()
        val writer = BackupContainer.Writer(DigestOutputStream(out, sha), password)
        writer.write(manifest)
        files.forEachIndexed { i, file ->
            val bytes = file.readBytes()
            if (hex(digest().digest(bytes)) != infos[i].sha256) throw BackupException(Problem.PHOTO)
            writer.write(bytes)
        }
        writer.finish()
        return Written(stored.size, sha.digest())
    }

    /** Copies the file into private storage and checks all of it. Nothing on the phone changes. */
    suspend fun open(source: InputStream, password: String): OpenBackup {
        val copy = File(cacheDir.apply { mkdirs() }, "$CACHE_PREFIX${UUID.randomUUID()}")
        var keep = false
        try {
            val sha = digest()
            val input = DigestInputStream(source, sha)
            copy.outputStream().use { out ->
                val buffer = ByteArray(64 * 1024)
                var total = 0L
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    total += n
                    if (total > MAX_FILE) throw BackupException(Problem.DAMAGED)
                    out.write(buffer, 0, n)
                }
            }
            lateinit var key: SecretKey
            val manifest = copy.inputStream().buffered().use { stream ->
                val reader = BackupContainer.Reader(stream) { salt, iterations ->
                    BackupContainer.deriveKey(password, salt, iterations).also { key = it }
                }
                val manifest = parse(reader.next(MAX_MANIFEST))
                manifest.photos.forEach { photo(reader, it) }
                reader.requireEnd()
                manifest
            }
            val items = manifest.entries.map { entry ->
                RestoreItem(
                    entry.profile.id, entry.profile.profileName, entry.updatedAt, entry.photo != null,
                    match(entry, manifest),
                )
            }
            return OpenBackup(copy, key, sha.digest(), manifest.createdAt, items, manifest).also { keep = true }
        } finally {
            if (!keep) copy.delete()
        }
    }

    private fun photo(reader: BackupContainer.Reader, info: PhotoInfo): ByteArray {
        val bytes = reader.next(MAX_PHOTO)
        if (bytes.size != info.size || hex(digest().digest(bytes)) != info.sha256) {
            throw BackupException(Problem.DAMAGED)
        }
        return bytes
    }

    private fun parse(bytes: ByteArray): Manifest = try {
        val root = JSONObject(String(bytes, Charsets.UTF_8))
        val payload = root.getInt("payloadVersion")
        if (payload > PAYLOAD_VERSION || root.getInt("databaseVersion") > DATABASE_VERSION) {
            throw BackupException(Problem.NEWER_VERSION)
        }
        if (payload < 1) throw BackupException(Problem.DAMAGED)
        val photoList = root.getJSONArray("photos")
        val photos = List(photoList.length()) {
            val o = photoList.getJSONObject(it)
            PhotoInfo(o.getInt("size"), o.getString("sha256"))
        }
        val list = root.getJSONArray("profiles")
        val entries = List(list.length()) {
            val o = list.getJSONObject(it)
            if (o.getInt("schemaVersion") > SCHEMA_VERSION) throw BackupException(Problem.NEWER_VERSION)
            Entry(profileFromJson(o), o.getLong("updatedAt"), if (o.isNull("photo")) null else o.getInt("photo"))
        }
        // IDs become part of file names, so only real UUIDs are accepted.
        val ids = entries.map { it.profile.id }
        if (ids.any { !UUID_PATTERN.matches(it) } || ids.toSet().size != ids.size) throw BackupException(Problem.DAMAGED)
        // Each photo belongs to exactly one profile.
        if (entries.mapNotNull { it.photo }.sorted() != photos.indices.toList()) throw BackupException(Problem.DAMAGED)
        Manifest(root.getLong("createdAt"), entries, photos)
    } catch (e: JSONException) {
        throw BackupException(Problem.DAMAGED, e)
    } catch (e: IllegalArgumentException) {
        throw BackupException(Problem.DAMAGED, e)
    } catch (e: StackOverflowError) {
        // The JSON reader recurses, so absurdly deep nesting in a crafted file would otherwise crash the app.
        throw BackupException(Problem.DAMAGED, e)
    }

    private suspend fun match(entry: Entry, manifest: Manifest): Match {
        val existing = repository.load(entry.profile.id) ?: return Match.NEW
        val same = existing.copy(photoPath = null) == entry.profile &&
            samePhoto(existing.photoPath, entry.photo?.let { manifest.photos[it] })
        return if (same) Match.IDENTICAL else Match.DIFFERENT
    }

    /** A photo whose file is missing counts as no photo. The file on the phone is never loaded whole. */
    private fun samePhoto(name: String?, backedUp: PhotoInfo?): Boolean {
        val file = name?.let { File(photos, it) }?.takeIf { it.isFile }
        if (file == null || backedUp == null) return file == null && backedUp == null
        val size = file.length()
        // Sizes first: an oversized or changed photo is different without being read.
        return size <= MAX_PHOTO && size == backedUp.size.toLong() && fileSha256(file) == backedUp.sha256
    }

    private fun fileSha256(file: File): String {
        val sha = digest()
        val buffer = ByteArray(64 * 1024)
        file.inputStream().use { input ->
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                sha.update(buffer, 0, n)
            }
        }
        return hex(sha.digest())
    }

    /**
     * Adds the selected profiles, all or none. A profile whose ID is already used gets a new ID, a new photo name
     * and "(restored)" after its name. Once started it is not cancelled.
     */
    suspend fun restore(backup: OpenBackup, selected: Set<String>): RestoreResult = withContext(NonCancellable) {
        restoring.withLock {
            cleanUpLocked()
            val manifest = backup.content as Manifest
            val (chosen, skipped) = manifest.entries.partition { it.profile.id in selected }
            val taken = repository.ids()
            val photoNames = mutableMapOf<Int, String>()
            val added = chosen.map { entry ->
                val original = entry.profile
                val duplicate = original.id in taken
                val id = if (duplicate) newId() else original.id
                val photoName = entry.photo?.let { index -> "$id-${UUID.randomUUID()}".also { photoNames[index] = it } }
                val name = if (duplicate) "${original.profileName} (restored)" else original.profileName
                StoredProfile(original.copy(id = id, profileName = name, photoPath = photoName), entry.updatedAt)
            }
            try {
                // The journal is written first, so that photos of an unfinished restore can be found and removed.
                writeJournal(photoNames.values)
                backup.file.inputStream().buffered().use { stream ->
                    val reader = BackupContainer.Reader(stream) { _, _ -> backup.key }
                    reader.next(MAX_MANIFEST)
                    manifest.photos.forEachIndexed { i, info ->
                        val bytes = photo(reader, info)
                        photoNames[i]?.let { writeDurably(File(photos, it), bytes) }
                    }
                    reader.requireEnd()
                }
                repository.insertRestored(added)
            } catch (e: Throwable) {
                cleanUpLocked()
                throw e
            }
            journal.delete()
            RestoreResult(added.map { it.profile.profileName }, skipped.map { it.profile.profileName })
        }
    }

    /** Removes photos left by a restore that did not finish, for example because the app was closed. */
    suspend fun cleanUp() = restoring.withLock { cleanUpLocked() }

    private suspend fun cleanUpLocked() {
        if (!journal.isFile) return
        val used = repository.photoPaths()
        journal.readLines()
            .filter { PHOTO_NAME.matches(it) && it !in used }
            .forEach { File(photos, it).delete() }
        journal.delete()
    }

    private fun writeJournal(names: Collection<String>) {
        val temporary = File(filesDir, "$JOURNAL.tmp")
        writeDurably(temporary, names.joinToString("\n").toByteArray())
        check(temporary.renameTo(journal)) { "Could not start the restore" }
    }

    private fun writeDurably(file: File, bytes: ByteArray) = FileOutputStream(file).use {
        it.write(bytes)
        it.fd.sync()
    }

    companion object {
        const val PAYLOAD_VERSION = 1
        const val DATABASE_VERSION = 1
        const val SCHEMA_VERSION = 1
        const val MAX_MANIFEST = 16 * 1024 * 1024
        const val MAX_PHOTO = 20 * 1024 * 1024
        const val MAX_FILE = 512L * 1024 * 1024
        private const val MARGIN = 1024 * 1024
        const val JOURNAL = "restore-journal"
        const val CACHE_PREFIX = "restore-"
        private const val UUID_TEXT = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
        private val UUID_PATTERN = Regex(UUID_TEXT)
        private val PHOTO_NAME = Regex("$UUID_TEXT-$UUID_TEXT")

        private fun digest() = MessageDigest.getInstance("SHA-256")
        private fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it) }
    }
}
