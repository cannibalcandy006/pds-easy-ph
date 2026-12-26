package ph.pdseasy.backup

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException

/**
 * Remembers the file of a backup that has not finished, so that it can be removed even if Android closed the app.
 *
 * A file is deleted only when all of this holds: it is the one the picker returned for this backup, it was empty
 * and newer than the opening of the picker (so it was created by it), and, for a later cleanup, it still has the
 * same name and time and is still empty. Anything else is kept, and the user is told its name if it may be left over.
 */
class PendingBackups(
    private val folder: File,
    private val documents: Documents,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private data class Entry(
        val uri: String,
        val name: String,
        val modified: Long?,
        val created: Boolean,
        val writing: Boolean = false,
    )

    private class Saved(val entries: List<Entry>, val notices: List<String>)

    /** Operations running in this process. A later cleanup leaves them alone. */
    private val active = mutableSetOf<String>()

    private val record get() = File(folder, RECORD)
    private val pickerTime get() = File(folder, PICKER)

    /** Call just before the file picker opens. Kept in a file because the app may be closed while it is open. */
    fun pickerOpened() {
        // Without it, the file is treated as not provably new and is never deleted.
        runCatching { pickerTime.writeText(now().toString()) }
    }

    /** The picker returned [uri]. A file with content is not recorded, so it can never be deleted. */
    @Synchronized
    fun chosen(uri: String) {
        val opened = runCatching { pickerTime.readText().toLong() }.getOrNull()
        pickerTime.delete()
        if (!runCatching { documents.isEmpty(uri) }.getOrDefault(false)) return
        val info = runCatching { documents.info(uri) }.getOrNull()
        val modified = info?.modified
        // A time in the future proves nothing either.
        val created = opened != null && modified != null &&
            modified in (opened - CLOCK_TOLERANCE)..(now() + CLOCK_TOLERANCE)
        documents.keepAccess(uri)
        active += uri
        val saved = read()
        write(saved.entries.filterNot { it.uri == uri } + Entry(uri, info?.name.orEmpty(), modified, created), saved.notices)
    }

    @Synchronized
    fun writing(uri: String) {
        val saved = read()
        write(saved.entries.map { if (it.uri == uri) it.copy(writing = true) else it }, saved.notices)
    }

    /** Finished, or not ours to touch: forget it without deleting anything. */
    @Synchronized
    fun forget(uri: String) = close(uri, notice = null)

    /** The user went back or cancelled before anything was written. */
    @Synchronized
    fun abandon(uri: String) {
        active -= uri
        read().entries.firstOrNull { it.uri == uri }?.let(::removeIfUntouched)
    }

    /** Writing or checking failed. The content is ours, so a file created for this backup is removed. */
    @Synchronized
    fun failed(uri: String) {
        val entry = read().entries.firstOrNull { it.uri == uri }
            ?: return close(uri, notice = incomplete(Entry(uri, "", null, created = false)))
        val removed = entry.created && runCatching { documents.delete(uri) }.getOrDefault(false)
        close(uri, notice = if (removed) null else incomplete(entry))
    }

    /** Cleans up after operations that never ended, for example because Android closed the app. */
    @Synchronized
    fun sweep() {
        read().entries.filterNot { it.uri in active }.forEach(::removeIfUntouched)
    }

    @Synchronized
    fun notices(): List<String> = read().notices

    @Synchronized
    fun dismissNotices() = write(read().entries, emptyList())

    private fun removeIfUntouched(entry: Entry) {
        val info = try {
            documents.info(entry.uri) ?: return close(entry.uri, notice = null)
        } catch (e: FileNotFoundException) {
            return close(entry.uri, notice = null)
        } catch (e: SecurityException) {
            return close(entry.uri, notice = leftOver(entry)) // access was not kept
        } catch (e: Exception) {
            // The storage is not there just now, for example an unplugged drive: try again next time.
            return if (entry.created) Unit else close(entry.uri, notice = leftOver(entry))
        }
        if (!entry.created) return close(entry.uri, notice = leftOver(entry))
        val empty = try {
            documents.isEmpty(entry.uri)
        } catch (e: Exception) {
            return
        }
        if (!empty || (info.size ?: 0) > 0) {
            // It has content now, so it is kept. If this app was writing it, the backup may be incomplete.
            return close(entry.uri, notice = if (entry.writing) incomplete(entry) else null)
        }
        // The same address can later hold another file of the same name.
        if (info.name != entry.name || info.modified != entry.modified) {
            // Keep it. Say so if it may be ours: writing had started, or the time can no longer be checked.
            val unsure = entry.writing || info.modified == null
            return close(entry.uri, notice = if (unsure) leftOver(entry) else null)
        }
        val removed = info.canDelete && runCatching { documents.delete(entry.uri) }.getOrDefault(false)
        close(entry.uri, notice = if (removed) null else leftOver(entry))
    }

    private fun label(entry: Entry) = if (entry.name.isEmpty()) "The file you chose" else "\"${entry.name}\""

    private fun leftOver(entry: Entry) =
        "${label(entry)} was not removed. If it is an empty file from an unfinished backup, you can delete it."

    private fun incomplete(entry: Entry) =
        "${label(entry)} may be an incomplete backup. Do not rely on it unless \"Restore backup\" can open it."

    private fun close(uri: String, notice: String?) {
        active -= uri
        documents.releaseAccess(uri)
        val saved = read()
        val notices = if (notice == null) saved.notices else (saved.notices + notice).distinct().takeLast(LIMIT)
        write(saved.entries.filterNot { it.uri == uri }, notices)
    }

    private fun read(): Saved = runCatching {
        val root = JSONObject(record.readText())
        val list = root.getJSONArray("entries")
        val notices = root.getJSONArray("notices")
        Saved(
            List(list.length()) {
                val o = list.getJSONObject(it)
                Entry(
                    o.getString("uri"), o.getString("name"), if (o.isNull("modified")) null else o.getLong("modified"),
                    o.getBoolean("created"), o.getBoolean("writing"),
                )
            },
            List(notices.length()) { notices.getString(it) },
        )
    }.getOrDefault(Saved(emptyList(), emptyList()))

    // A record that cannot be read or saved means nothing extra is deleted, and never a crash (full storage).
    private fun write(entries: List<Entry>, notices: List<String>) {
        runCatching { save(entries, notices) }
    }

    private fun save(entries: List<Entry>, notices: List<String>) {
        if (entries.isEmpty() && notices.isEmpty()) {
            record.delete()
            return
        }
        val list = JSONArray()
        entries.takeLast(LIMIT).forEach {
            list.put(
                JSONObject().put("uri", it.uri).put("name", it.name).put("modified", it.modified)
                    .put("created", it.created).put("writing", it.writing),
            )
        }
        val temporary = File(folder, "$RECORD.tmp")
        temporary.writeText(JSONObject().put("entries", list).put("notices", JSONArray(notices)).toString())
        temporary.renameTo(record)
    }

    companion object {
        const val RECORD = "pending-backup.json"
        private const val PICKER = "picker-opened"

        /** Some drives store times in two-second steps. */
        const val CLOCK_TOLERANCE = 3000L
        private const val LIMIT = 5
    }
}
