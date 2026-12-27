package ph.pdseasy

import android.database.sqlite.SQLiteException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ph.pdseasy.backup.*
import ph.pdseasy.data.PdsDatabase
import ph.pdseasy.data.ProfileRepository
import ph.pdseasy.data.StoredProfile
import ph.pdseasy.model.*
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.io.RandomAccessFile
import java.lang.reflect.Modifier
import java.nio.ByteBuffer
import java.util.UUID
import javax.crypto.spec.SecretKeySpec

private const val PASSWORD = "fictional test password"

// All data here is made up.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class BackupTest {
    @get:Rule val folder = TemporaryFolder()
    private val databases = mutableListOf<PdsDatabase>()

    /** One installation of the app: its own database, files and cache. */
    private inner class Phone(newId: () -> String = { UUID.randomUUID().toString() }) {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), PdsDatabase::class.java)
            .allowMainThreadQueries().build().also { databases += it }
        val repo = ProfileRepository(db)
        val files: File = folder.newFolder()
        val cache: File = folder.newFolder()
        val store = BackupStore(repo, files, cache, newId = newId)
        val photos = File(files, "photos").apply { mkdirs() }

        fun add(profile: Profile, photo: ByteArray? = null, updatedAt: Long = 1000): Profile {
            val name = photo?.let { "${profile.id}-${UUID.randomUUID()}".also { n -> File(photos, n).writeBytes(it) } }
            val stored = profile.copy(photoPath = name)
            runBlocking { repo.insertRestored(listOf(StoredProfile(stored, updatedAt))) }
            return stored
        }

        fun all() = runBlocking { repo.allForBackup() }
        fun photoFiles() = photos.listFiles().orEmpty().associate { it.name to it.readBytes().toList() }
        fun backup(password: String = PASSWORD, leaveOut: Set<String> = emptySet()): ByteArray =
            ByteArrayOutputStream().also { runBlocking { store.write(it, password, 1, leaveOut) } }.toByteArray()
        fun open(bytes: ByteArray, password: String = PASSWORD) =
            runBlocking { store.open(ByteArrayInputStream(bytes), password) }
        fun restore(backup: OpenBackup, ids: Set<String> = backup.items.map { it.id }.toSet()) =
            runBlocking { store.restore(backup, ids) }
    }

    @After fun close() = databases.forEach { it.close() }

    private fun id() = UUID.randomUUID().toString()
    private val photo = ByteArray(5000) { (it * 7).toByte() }

    /** Every field of the model filled in. */
    private fun full(id: String = id()): Profile {
        val name = PersonName("SAMPLE", "JUAN", "JR.", "PEÑA")
        val address = Address("1", "Fake St", "Fake Village", "Fake Barangay", "Fake City", "Fake Province", "0000")
        fun a(n: String) = Answer(false, "FAKE $n")
        return Profile(
            id = id,
            profileName = "Buo ñ 日本",
            personalInformation = PersonalInformation(
                name, "01/02/2000", "Fake City", SexAtBirth.FEMALE, CivilStatus.OTHERS, "Fake", "1.60", "50", "O+",
                "1", "2", "3", "4", "5", "6", Citizenship(true, false, CitizenshipMode.BY_NATURALIZATION, "Japan"),
                address, address, "000", "0900", "fake@example.com",
            ),
            familyBackground = FamilyBackground(
                Spouse(name, "Fake", "Fake Co", "Fake Address", "000"),
                listOf(Child("A", "01/01/2020"), Child("B", "01/01/2021")),
                name,
                MaidenName("A", "B", "C"),
            ),
            educationalBackground = listOf(
                Education(Level.COLLEGE, "School", "Course", "2018", "2022", "Units", "2022", "Honors"),
            ),
            civilServiceEligibility = listOf(Eligibility("E", "80", "01/01/2023", "Fake", "123", "01/01/2030")),
            workExperience = listOf(WorkExperience("01/01/2023", "Present", "Clerk", "Office", "1", "1-1", "Perm", true)),
            voluntaryWork = listOf(VoluntaryWork("Org", "01/01/2020", "01/02/2020", "8", "Helper")),
            learningAndDevelopment = listOf(LearningAndDevelopment("T", "01/01/2024", "01/02/2024", "8", "Tech", "Org")),
            specialSkillsAndHobbies = listOf("B", "A"),
            nonAcademicDistinctionsRecognition = listOf("C"),
            membershipInAssociationOrganization = listOf("N/A"),
            questions = Questions(
                a("34a"), a("34b"), a("35a"), a("35b"), "01/01/2000", "STATUS", a("36"), a("37"), a("38a"), a("38b"),
                a("39"), a("40a"), a("40b"), a("40c"),
            ),
            references = listOf(Reference("R", "Address", "000")),
            governmentIssuedId = GovernmentIssuedId("Fake ID", "000", "01/01/2020", "Fake"),
            dateAccomplished = "01/01/2026",
            photoPath = "set by add()",
        )
    }

    private fun assertProblem(expected: Problem, block: () -> Unit) {
        val e = assertThrows(BackupException::class.java) { block() }
        assertEquals(expected, e.problem)
    }

    // Completeness

    private fun assertFilled(value: Any?, path: String) {
        assertNotNull("Fill $path in full() and add it to ProfileJson.kt", value)
        when (value) {
            is String -> assertTrue(path, value.isNotEmpty())
            is Number, is Boolean, is Enum<*> -> Unit
            is List<*> -> {
                assertTrue(path, value.isNotEmpty())
                value.forEachIndexed { i, item -> assertFilled(item, "$path[$i]") }
            }
            else -> value!!.javaClass.declaredFields.filterNot { Modifier.isStatic(it.modifiers) }.forEach {
                it.isAccessible = true
                assertFilled(it.get(value), "$path.${it.name}")
            }
        }
    }

    @Test fun everyModelFieldIsInTheBackupFormat() {
        val profile = full()
        assertFilled(profile, "profile")
        // The photo name is left out on purpose: restore makes a new one.
        assertEquals(profile.copy(photoPath = null), profileFromJson(JSONObject(profile.toJson().toString())))
        assertEquals(Profile("a", "b"), profileFromJson(JSONObject(Profile("a", "b").toJson().toString())))
    }

    private fun fields(value: Any) =
        value.javaClass.declaredFields.filterNot { Modifier.isStatic(it.modifiers) }.onEach { it.isAccessible = true }

    private fun assertSameKeys(model: Any, json: Any, path: String) {
        when (model) {
            is List<*> -> model.forEachIndexed { i, item -> assertSameKeys(item!!, (json as JSONArray).get(i), "$path[$i]") }
            is String, is Number, is Boolean, is Enum<*> -> Unit
            else -> {
                json as JSONObject
                val expected = fields(model).map { it.name }.toSet() - "photoPath"
                assertEquals("Keys of $path", expected, json.keys().asSequence().toSet())
                expected.forEach { key ->
                    assertSameKeys(fields(model).single { it.name == key }.get(model)!!, json.get(key), "$path.$key")
                }
            }
        }
    }

    /** Every place a key can be taken out of the JSON, as a list of steps from the top. */
    private fun keyPaths(json: Any, above: List<Any> = emptyList()): List<List<Any>> = when (json) {
        is JSONObject -> json.keys().asSequence().toList().flatMap {
            listOf(above + it) + keyPaths(json.get(it), above + it)
        }
        is JSONArray -> (0 until json.length()).flatMap { keyPaths(json.get(it), above + it) }
        else -> emptyList()
    }

    private fun without(json: JSONObject, path: List<Any>): JSONObject {
        val copy = JSONObject(json.toString())
        var at: Any = copy
        path.dropLast(1).forEach { step ->
            at = if (step is Int) (at as JSONArray).get(step) else (at as JSONObject).get(step as String)
        }
        (at as JSONObject).remove(path.last() as String)
        return copy
    }

    // Catches a new field even if it has a default value, which "is it filled" alone would not.
    @Test fun theBackupKeysAreExactlyTheModelFields() {
        val profile = full()
        assertSameKeys(profile, profile.toJson(), "profile")
    }

    @Test fun everyBackupKeyIsReadBack() {
        // Values that differ from the defaults, so that a key that is not read shows.
        val profile = full().copy(schemaVersion = 2, formRevision = "Test revision", photoPath = null)
        val json = profile.toJson()
        keyPaths(json).forEach { path ->
            val read = runCatching { profileFromJson(without(json, path)) }.getOrNull()
            assertNotEquals("$path is written but not read, or full() leaves it at its default", profile, read)
        }
    }

    private fun rows(phone: Phone, table: String): List<Map<String, String?>> =
        phone.db.openHelper.readableDatabase.query("SELECT * FROM $table").use { c ->
            buildList {
                while (c.moveToNext()) {
                    add(c.columnNames.associateWith { c.getString(c.getColumnIndexOrThrow(it)) })
                }
            }
        }

    @Test fun everyDatabaseColumnSurvivesARoundTrip() {
        val source = Phone()
        source.add(full(), photo, updatedAt = 123)
        val target = Phone()
        target.open(source.backup()).use { target.restore(it) }
        // A new entity or column changes this value. Then check the backup format before updating it.
        val hash = source.db.openHelper.readableDatabase.query("SELECT identity_hash FROM room_master_table")
            .use { it.moveToFirst(); it.getString(0) }
        assertEquals("506ffb96c6d18f68a22faa8ed4782350", hash)
        val tables = listOf(
            "profile", "child", "education", "eligibility", "work_experience", "voluntary_work",
            "learning_development", "other_information", "reference_person",
        )
        tables.forEach { table ->
            val before = rows(source, table)
            assertTrue(table, before.isNotEmpty())
            before.forEach { row -> row.forEach { (column, value) -> assertNotNull("$table.$column", value) } }
            assertEquals(table, before.map { it - "photoPath" }, rows(target, table).map { it - "photoPath" })
        }
    }

    @Test fun databaseVersionMatches() {
        assertEquals(BackupStore.DATABASE_VERSION, Phone().db.openHelper.readableDatabase.version)
    }

    // Correct password, several profiles, different installations

    @Test fun restoresEverythingOnAnotherInstallation() {
        val old = Phone()
        val first = old.add(full(), photo, updatedAt = 111)
        val second = old.add(Profile(id(), "Empty"), updatedAt = 222)
        val third = old.add(sampleProfile(id()), ByteArray(3) { 1 }, updatedAt = 333)
        val bytes = old.backup()

        val new = Phone()
        new.open(bytes).use { backup ->
            assertEquals(listOf(Match.NEW, Match.NEW, Match.NEW), backup.items.map { it.match })
            assertEquals(3, new.restore(backup).added.size)
        }
        val restored = new.all()
        assertEquals(listOf(111L, 222L, 333L), restored.map { it.updatedAt })
        assertEquals(
            listOf(first, second, third).map { it.copy(photoPath = null) },
            restored.map { it.profile.copy(photoPath = null) },
        )
        assertArrayEquals(photo, File(new.photos, restored[0].profile.photoPath!!).readBytes())
        assertNull(restored[1].profile.photoPath)
        assertTrue(restored[2].profile.photoPath!!.startsWith("${third.id}-"))
        assertEquals(2, new.photoFiles().size)
        assertFalse(File(new.files, BackupStore.JOURNAL).exists())
        assertTrue(new.cache.listFiles()!!.isEmpty())
    }

    @Test fun readsTheFixedVersion1Backup() {
        // Written by a separate implementation of the format. It must stay readable by every later version.
        val bytes = javaClass.classLoader!!.getResourceAsStream("fictional-v1.pdsbak")!!.readBytes()
        val phone = Phone()
        phone.open(bytes).use { phone.restore(it) }
        val saved = phone.all().single()
        assertEquals(1780000000000, saved.updatedAt)
        assertEquals("Golden", saved.profile.profileName)
        assertEquals("PEÑA", saved.profile.personalInformation.name.middleName)
        assertEquals(CivilStatus.SINGLE, saved.profile.personalInformation.civilStatus)
        assertEquals(listOf("A", "B"), saved.profile.specialSkillsAndHobbies)
        assertEquals(Answer(false, "FAKE KEPT"), saved.profile.questions.q34a)
        assertEquals(false, saved.profile.workExperience.single().govtService)
        assertEquals("FICTIONAL PHOTO BYTES", File(phone.photos, saved.profile.photoPath!!).readText())
    }

    @Test fun nothingReadableAndSaltAndNonceAreNewEachTime() {
        val phone = Phone()
        phone.add(full(), "PLAINPHOTOMARKER".toByteArray())
        val a = phone.backup()
        val b = phone.backup()
        val text = String(a, Charsets.ISO_8859_1)
        listOf("SAMPLE", "profileName", "PLAINPHOTOMARKER", PASSWORD).forEach { assertFalse(it, text.contains(it)) }
        val salt = 15 until 47
        val prefix = 47 until 55
        assertFalse(a.sliceArray(salt).contentEquals(b.sliceArray(salt)))
        assertFalse(a.sliceArray(prefix).contentEquals(b.sliceArray(prefix)))
    }

    // Passwords

    @Test fun wrongPasswordChangesNothing() {
        val source = Phone().apply { add(full(), photo) }
        val bytes = source.backup()
        val target = Phone().apply { add(full(), photo) }
        val before = target.all()
        val files = target.photoFiles()
        assertProblem(Problem.WRONG_PASSWORD_OR_DAMAGED) { target.open(bytes, "fictional test passwore") }
        assertEquals(before, target.all())
        assertEquals(files, target.photoFiles())
        assertTrue(target.cache.listFiles()!!.isEmpty())
    }

    @Test fun sameCharactersTypedDifferentlyStillOpen() {
        val phone = Phone().apply { add(Profile(id(), "A")) }
        val bytes = phone.backup("contraseña ng pagsubok")
        phone.open(bytes, "contrasen\u0303a ng pagsubok").close()
    }

    @Test fun shortPasswordsAreRefused() {
        assertFalse(BackupContainer.isLongEnough("123456789"))
        assertTrue(BackupContainer.isLongEnough("1234567890"))
        assertThrows(IllegalArgumentException::class.java) { Phone().backup("short") }
    }

    // Corrupted and hostile files

    private fun recordStarts(bytes: ByteArray): List<Int> {
        val starts = mutableListOf<Int>()
        var at = BackupContainer.HEADER_BYTES
        while (at < bytes.size) {
            starts += at
            at += 4 + ByteBuffer.wrap(bytes, at, 4).int
        }
        return starts
    }

    private fun ByteArray.flip(at: Int) = copyOf().also { it[at] = (it[at].toInt() xor 1).toByte() }

    private fun ByteArray.withInt(at: Int, value: Int) = copyOf().also { ByteBuffer.wrap(it).putInt(at, value) }

    @Test fun damageAnywhereIsRejected() {
        val source = Phone()
        source.add(Profile(id(), "A"), ByteArray(100) { 1 }, updatedAt = 1)
        source.add(Profile(id(), "B"), ByteArray(100) { 2 }, updatedAt = 2)
        val good = source.backup()
        val (manifest, first, second) = recordStarts(good)
        val target = Phone()
        fun rejected(problem: Problem, bytes: ByteArray) {
            assertProblem(problem) { target.open(bytes) }
            assertTrue(target.cache.listFiles()!!.isEmpty())
        }
        rejected(Problem.NOT_A_BACKUP, good.flip(0))
        rejected(Problem.NOT_A_BACKUP, ByteArray(0))
        rejected(Problem.NOT_A_BACKUP, "not a backup at all".toByteArray())
        rejected(Problem.WRONG_PASSWORD_OR_DAMAGED, good.flip(20)) // salt
        rejected(Problem.WRONG_PASSWORD_OR_DAMAGED, good.flip(50)) // nonce prefix
        rejected(Problem.WRONG_PASSWORD_OR_DAMAGED, good.flip(manifest + 10))
        rejected(Problem.DAMAGED, good.flip(first + 10))
        rejected(Problem.DAMAGED, good.flip(good.size - 1))
        rejected(Problem.DAMAGED, good.copyOf(30)) // cut in the header
        rejected(Problem.DAMAGED, good.copyOf(first + 2)) // cut in a length
        rejected(Problem.DAMAGED, good.copyOf(second)) // last record missing
        rejected(Problem.DAMAGED, good.copyOf(good.size - 1))
        rejected(Problem.DAMAGED, good + byteArrayOf(0))
        rejected(Problem.DAMAGED, good + good.copyOfRange(second, good.size)) // extra record
        val swapped = good.copyOf(first) + good.copyOfRange(second, good.size) + good.copyOfRange(first, second)
        rejected(Problem.DAMAGED, swapped)
        assertTrue(target.all().isEmpty())
        assertTrue(target.photoFiles().isEmpty())
    }

    @Test fun hostileSizesAndVersionsAreRejected() {
        val good = Phone().apply { add(Profile(id(), "A")) }.backup()
        val target = Phone()
        assertProblem(Problem.DAMAGED) { target.open(good.withInt(11, 1)) } // too few iterations
        assertProblem(Problem.DAMAGED) { target.open(good.withInt(11, Int.MAX_VALUE)) }
        assertProblem(Problem.DAMAGED) { target.open(good.withInt(BackupContainer.HEADER_BYTES, Int.MAX_VALUE)) }
        assertProblem(Problem.DAMAGED) { target.open(good.withInt(BackupContainer.HEADER_BYTES, -1)) }
        assertProblem(Problem.NEWER_VERSION) { target.open(good.copyOf().also { it[9] = 2 }) }
        assertProblem(Problem.NEWER_VERSION) { target.open(good.copyOf().also { it[10] = 2 }) }
    }

    /** A correctly encrypted file with whatever content an attacker might choose. */
    private fun crafted(change: JSONObject.(profile: JSONObject) -> Unit): ByteArray {
        val profile = Profile("11111111-2222-4333-8444-555555555555", "A").toJson().put("updatedAt", 1)
        val manifest = JSONObject().put("payloadVersion", 1).put("databaseVersion", 1).put("createdAt", 1)
            .put("profiles", JSONArray().put(profile)).put("photos", JSONArray())
        manifest.change(profile)
        return ByteArrayOutputStream().also {
            BackupContainer.Writer(it, PASSWORD).apply { write(manifest.toString().toByteArray()); finish() }
        }.toByteArray()
    }

    @Test fun hostileContentIsRejected() {
        val target = Phone()
        fun rejected(problem: Problem, change: JSONObject.(JSONObject) -> Unit) {
            val bytes = crafted(change)
            assertProblem(problem) { target.open(bytes) }
        }
        target.open(crafted { }).close()
        rejected(Problem.NEWER_VERSION) { put("payloadVersion", 2) }
        rejected(Problem.NEWER_VERSION) { put("databaseVersion", 2) }
        rejected(Problem.NEWER_VERSION) { it.put("schemaVersion", 2) }
        rejected(Problem.DAMAGED) { it.put("id", "../../databases/pds.db") }
        rejected(Problem.DAMAGED) { it.remove("profileName") }
        rejected(Problem.DAMAGED) { it.put("personalInformation", JSONObject().put("sexAtBirth", "OTHER")) }
        rejected(Problem.DAMAGED) { it.put("photo", 0) } // a photo that is not there
        rejected(Problem.DAMAGED) { getJSONArray("photos").put(JSONObject().put("size", 1).put("sha256", "x")) }
        rejected(Problem.DAMAGED) { getJSONArray("profiles").put(JSONObject(it.toString())) } // same ID twice
    }

    // Missing and oversized photos

    @Test fun missingOrHugePhotoNeedsAgreement() {
        val source = Phone()
        val missing = source.add(Profile(id(), "Missing"), photo)
        val huge = source.add(Profile(id(), "Huge"), byteArrayOf(1))
        File(source.photos, missing.photoPath!!).delete()
        File(source.photos, huge.photoPath!!).writeBytes(ByteArray(BackupStore.MAX_PHOTO + 1))
        val issues = runBlocking { source.store.photoIssues() }
        assertEquals(setOf(missing.id to false, huge.id to true), issues.map { it.profileId to it.tooLarge }.toSet())
        assertProblem(Problem.PHOTO) { source.backup() }

        val bytes = source.backup(leaveOut = issues.map { it.profileId }.toSet())
        val target = Phone()
        target.open(bytes).use { backup ->
            assertTrue(backup.items.none { it.hasPhoto })
            target.restore(backup)
        }
        assertTrue(target.all().all { it.profile.photoPath == null })
        // The profiles that were backed up are as they were.
        assertEquals(setOf(missing, huge), source.all().map { it.profile }.toSet())
    }

    // Duplicate IDs and preservation

    @Test fun takenIdGetsACopyAndTheOriginalIsUntouched() {
        val phone = Phone()
        val original = phone.add(full(), photo)
        val bytes = phone.backup()
        runBlocking { phone.repo.save(original.copy(dateAccomplished = "02/02/2026")) }
        val before = phone.all().single()
        val files = phone.photoFiles()

        phone.open(bytes).use { backup ->
            assertEquals(Match.DIFFERENT, backup.items.single().match)
            phone.restore(backup)
        }
        val all = phone.all().associateBy { it.profile.id }
        assertEquals(before, all[original.id])
        val copy = all.values.single { it.profile.id != original.id }.profile
        assertEquals("${original.profileName} (restored)", copy.profileName)
        // Every child record came along under the new ID.
        assertEquals(
            original.copy(id = copy.id, profileName = copy.profileName, photoPath = copy.photoPath),
            copy,
        )
        assertTrue(copy.photoPath!!.startsWith("${copy.id}-"))
        assertEquals(files.size + 1, phone.photoFiles().size)
        files.forEach { (name, content) -> assertEquals(content, phone.photoFiles()[name]) }

        // Deleting the copy leaves the original's photo and records alone.
        runBlocking { phone.repo.delete(copy.id) }
        assertEquals(before, phone.all().single())
    }

    @Test fun identicalProfilesAreRecognizedAndCanBeSkipped() {
        val phone = Phone()
        phone.add(full(), photo)
        val bytes = phone.backup()
        val before = phone.all()
        phone.open(bytes).use { backup ->
            assertEquals(Match.IDENTICAL, backup.items.single().match)
            val result = phone.restore(backup, emptySet())
            assertTrue(result.added.isEmpty())
            assertEquals(1, result.skipped.size)
        }
        assertEquals(before, phone.all())
        assertEquals(1, phone.photoFiles().size)
    }

    /** Backs up one profile, changes its photo file on the same phone, and reports how the two compare. */
    private fun matchAfter(backedUp: ByteArray?, change: (File) -> Unit = {}): Match {
        val phone = Phone()
        val profile = phone.add(full(), backedUp)
        val bytes = phone.backup(leaveOut = if (backedUp == null) setOf(profile.id) else emptySet())
        change(File(phone.photos, profile.photoPath ?: "none"))
        return phone.open(bytes).use { it.items.single().match }
    }

    /** Larger than one hashing buffer. */
    private val longPhoto = ByteArray(200_000) { (it * 31).toByte() }

    @Test fun photoLongerThanOneBufferIsIdentical() {
        assertEquals(Match.IDENTICAL, matchAfter(longPhoto))
    }

    @Test fun sameSizeWithADifferentLastByteIsDifferent() {
        val changed = longPhoto.copyOf().also { it[it.lastIndex]++ }
        assertEquals(Match.DIFFERENT, matchAfter(longPhoto) { it.writeBytes(changed) })
    }

    @Test fun photoOfADifferentSizeIsDifferent() {
        assertEquals(Match.DIFFERENT, matchAfter(photo) { it.appendBytes(byteArrayOf(1)) })
    }

    @Test fun noPhotoOnEitherSideIsIdentical() {
        assertEquals(Match.IDENTICAL, matchAfter(null))
    }

    @Test fun photoOnlyInTheBackupIsDifferent() {
        assertEquals(Match.DIFFERENT, matchAfter(photo) { assertTrue(it.delete()) })
    }

    @Test fun hugePhotoLeftOutOfTheBackupIsDifferentAndNeverLoaded() {
        val phone = Phone()
        val profile = phone.add(full(), byteArrayOf(1))
        // A sparse file over 2 GB: it takes almost no disk space, and cannot be loaded into one array.
        RandomAccessFile(File(phone.photos, profile.photoPath!!), "rw").use { it.setLength(3L * 1024 * 1024 * 1024) }
        val bytes = phone.backup(leaveOut = setOf(profile.id))
        phone.open(bytes).use { backup ->
            assertFalse(backup.items.single().hasPhoto)
            assertEquals(Match.DIFFERENT, backup.items.single().match)
        }
        assertEquals(profile, phone.all().single().profile)
    }

    @Test fun backupChangesNothing() {
        val phone = Phone()
        phone.add(full(), photo, updatedAt = 5)
        phone.add(sampleProfile(id()).copy(photoPath = null), updatedAt = 6)
        val before = phone.all()
        val files = phone.photoFiles()
        phone.backup()
        assertEquals(before, phone.all())
        assertEquals(files, phone.photoFiles())
        assertTrue(phone.cache.listFiles()!!.isEmpty())
    }

    // Interruptions

    @Test fun failureInTheMiddleOfARestoreAddsNothing() {
        val taken = id()
        val source = Phone()
        source.add(full(), photo, updatedAt = 1) // inserted first
        source.add(full(taken), photo, updatedAt = 2) // then this one fails
        val bytes = source.backup()
        // The "new" ID is already used, so the second insert is refused by the database.
        val target = Phone(newId = { taken })
        target.add(Profile(taken, "Mine"), byteArrayOf(9))
        val before = target.all()
        val files = target.photoFiles()

        target.open(bytes).use { backup ->
            assertThrows(SQLiteException::class.java) { target.restore(backup) }
        }
        assertEquals(before, target.all())
        assertEquals(files, target.photoFiles())
        assertFalse(File(target.files, BackupStore.JOURNAL).exists())
    }

    @Test fun cleanUpAfterTheAppWasClosedKeepsPhotosInUse() {
        val phone = Phone()
        val used = phone.add(Profile(id(), "A"), photo).photoPath!!
        val orphan = "${id()}-${id()}"
        File(phone.photos, orphan).writeBytes(photo)
        val outside = File(phone.files, "keep").apply { writeText("x") }
        File(phone.files, BackupStore.JOURNAL).writeText("$used\n$orphan\n../keep")
        runBlocking { phone.store.cleanUp() }
        assertEquals(setOf(used), phone.photoFiles().keys)
        assertTrue(outside.exists())
        assertFalse(File(phone.files, BackupStore.JOURNAL).exists())
    }

    @Test fun interruptedWritingFailsAndThePartialFileIsRejected() {
        val phone = Phone()
        phone.add(full(), photo)
        val kept = ByteArrayOutputStream()
        val failing = object : OutputStream() {
            override fun write(b: Int) {
                if (kept.size() >= 1000) throw IOException("storage removed")
                kept.write(b)
            }
        }
        assertThrows(IOException::class.java) { runBlocking { phone.store.write(failing, PASSWORD, 1) } }
        assertProblem(Problem.DAMAGED) { phone.open(kept.toByteArray()) }
    }

    @Test fun interruptedReadingLeavesNoCopy() {
        val phone = Phone()
        val failing = object : InputStream() {
            private var left = 100
            override fun read(): Int = if (left-- > 0) 1 else throw IOException("storage removed")
        }
        assertThrows(IOException::class.java) { runBlocking { phone.store.open(failing, PASSWORD) } }
        assertTrue(phone.cache.listFiles()!!.isEmpty())
    }

    // Cryptography

    @Test fun passwordsAreUtf8LikeOtherImplementations() {
        // Expected value computed separately with Python's hashlib.
        val key = BackupContainer.deriveKey("contrase\u00f1a ng pagsubok \u65e5\u672c", ByteArray(32) { it.toByte() }, 600_000)
        assertEquals(
            "c7d1fd4d5a7ff1c620fa579bbf2bb5b9d302b29b0ea13aec50ea106a2392b839",
            key.encoded.joinToString("") { "%02x".format(it) },
        )
    }

    @Test fun iterationLimitsAreExact() {
        val good = crafted { }
        fun asked(iterations: Int): Int? {
            var seen: Int? = null
            runCatching {
                BackupContainer.Reader(ByteArrayInputStream(good.withInt(11, iterations))) { _, n ->
                    seen = n
                    SecretKeySpec(ByteArray(32), "AES")
                }
            }
            return seen
        }
        assertNull(asked(599_999))
        assertEquals(600_000, asked(600_000))
        assertEquals(5_000_000, asked(5_000_000))
        assertNull(asked(5_000_001))
        assertNull(asked(-1))
    }

    @Test fun equalRecordsEncryptDifferentlyAndCannotBeBorrowed() {
        fun file() = ByteArrayOutputStream().also {
            BackupContainer.Writer(it, PASSWORD).apply {
                repeat(2) { write(ByteArray(64)) }
                finish()
            }
        }.toByteArray()
        val a = file()
        val b = file()
        val (first, second) = recordStarts(a)
        assertFalse(a.copyOfRange(first, second).contentEquals(a.copyOfRange(second, a.size)))
        // A record from another backup with the same password does not fit.
        val mixed = a.copyOf(second) + b.copyOfRange(second, b.size)
        val reader = BackupContainer.Reader(ByteArrayInputStream(mixed)) { salt, n ->
            BackupContainer.deriveKey(PASSWORD, salt, n)
        }
        reader.next(64)
        assertProblem(Problem.DAMAGED) { reader.next(64) }
    }

    private fun encrypted(manifest: String) = ByteArrayOutputStream().also {
        BackupContainer.Writer(it, PASSWORD).apply { write(manifest.toByteArray()); finish() }
    }.toByteArray()

    @Test fun malformedManifestsAreRejectedWithoutCrashing() {
        val target = Phone()
        listOf("", "null", "[]", "not json", "{}", "{\"a\":" + "[".repeat(200_000)).forEach {
            val bytes = encrypted(it)
            assertProblem(Problem.DAMAGED) { target.open(bytes) }
        }
        val negative = crafted { profile ->
            profile.put("photo", 0)
            put("photos", JSONArray().put(JSONObject().put("size", -1).put("sha256", "")))
        }
        // The photo record it promises is not there.
        assertProblem(Problem.DAMAGED) { target.open(negative) }
        assertTrue(target.all().isEmpty())
    }
}
