package ph.pdseasy

import android.net.Uri
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ph.pdseasy.backup.PendingBackups
import java.io.File

private const val OPENED = 1_700_000_000_000L

// When the file of an unfinished backup is removed, and above all when it is not.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class PendingBackupsTest {
    @get:Rule val folder = TemporaryFolder()
    private val provider = FakeDocuments()
    private val home by lazy { folder.newFolder("private") }

    /** A new instance over the same private folder is the app started again. */
    private fun start() = PendingBackups(home, provider, now = { OPENED })

    private fun uri(file: File) = Uri.fromFile(file).toString()

    private fun document(name: String, content: String = "", modified: Long = OPENED + 2000) =
        File(folder.root, name).apply {
            writeText(content)
            assertTrue(setLastModified(modified))
        }

    private fun PendingBackups.pick(file: File) {
        pickerOpened()
        chosen(uri(file))
    }

    @Test fun backRemovesOnlyTheNewEmptyFile() {
        val other = document("other.pdsbak")
        val file = document("new.pdsbak")
        start().apply {
            pick(file)
            abandon(uri(file))
            assertTrue(notices().isEmpty())
        }
        assertFalse(file.exists())
        assertTrue(other.exists())
        assertEquals(listOf(uri(file)), provider.deleted)
        assertFalse(File(home, PendingBackups.RECORD).exists())
    }

    @Test fun anEmptyFileThatExistedBeforeIsKept() {
        val file = document("old.pdsbak", modified = OPENED - 60_000)
        start().apply {
            pick(file)
            abandon(uri(file))
            assertTrue(notices().single().contains("old.pdsbak"))
        }
        assertTrue(file.exists())
    }

    @Test fun aFileWithContentIsNeverRecorded() {
        val file = document("full.pdsbak", "an earlier backup")
        start().apply {
            pick(file)
            abandon(uri(file))
            failed(uri(file))
        }
        start().sweep()
        assertEquals("an earlier backup", file.readText())
        assertTrue(provider.deleted.isEmpty())
    }

    @Test fun withoutAFileTimeNothingIsDeleted() {
        provider.reportsTime = false
        val file = document("a.pdsbak")
        start().apply {
            pick(file)
            abandon(uri(file))
            assertEquals(1, notices().size)
        }
        assertTrue(file.exists())
    }

    @Test fun removedAtTheNextStartAfterAndroidClosedTheApp() {
        val file = document("a.pdsbak")
        start().pick(file) // then the process dies on the password screen
        start().sweep()
        assertFalse(file.exists())
    }

    @Test fun closedWhileThePickerWasOpen() {
        start().pickerOpened() // process dies here
        val file = document("a.pdsbak")
        val next = start()
        next.sweep()
        next.chosen(uri(file)) // the result is delivered to the new process
        next.sweep() // the operation is running: left alone
        assertTrue(file.exists())
        next.abandon(uri(file))
        assertFalse(file.exists())
    }

    @Test fun aRunningBackupIsLeftAlone() {
        val file = document("a.pdsbak")
        start().apply {
            pick(file)
            sweep()
        }
        assertTrue(file.exists())
    }

    @Test fun aFileThatChangedSinceIsKept() {
        val withContent = document("content.pdsbak")
        val replaced = document("replaced.pdsbak")
        start().apply {
            pick(withContent)
            pick(replaced)
        }
        withContent.writeText("something else")
        replaced.setLastModified(OPENED + 60_000) // another empty file under the same name
        start().sweep()
        assertTrue(withContent.exists())
        assertTrue(replaced.exists())
        assertTrue(provider.deleted.isEmpty())
    }

    @Test fun aPartFileFromAClosedAppIsKeptAndReported() {
        val file = document("part.pdsbak")
        start().apply {
            pick(file)
            writing(uri(file))
        }
        file.writeText("PDSEZBAK half")
        val next = start()
        next.sweep()
        assertTrue(file.exists())
        assertTrue(next.notices().single().contains("incomplete"))
    }

    @Test fun aFailedWriteRemovesANewFileOnly() {
        val new = document("new.pdsbak")
        val old = document("old.pdsbak", modified = OPENED - 60_000)
        start().apply {
            listOf(new, old).forEach {
                pick(it)
                writing(uri(it))
                it.writeText("half")
                failed(uri(it))
            }
            assertTrue(notices().single().contains("old.pdsbak"))
        }
        assertFalse(new.exists())
        assertTrue(old.exists())
    }

    @Test fun aFinishedBackupIsNeverTouchedAgain() {
        val file = document("done.pdsbak")
        start().apply {
            pick(file)
            forget(uri(file))
        }
        start().sweep()
        assertTrue(file.exists())
    }

    private fun refused(setUp: FakeDocuments.() -> Unit) {
        provider.canDelete = true
        provider.deleteResult = true
        provider.deleteThrows = false
        provider.accessLost = false
        val file = document("kept.pdsbak")
        start().pick(file)
        provider.setUp()
        val next = start()
        next.sweep()
        assertTrue(file.exists())
        assertTrue(next.notices().single().contains("not removed"))
        next.dismissNotices()
        next.sweep()
        assertTrue(next.notices().isEmpty())
        assertFalse(File(home, PendingBackups.RECORD).exists())
    }

    @Test fun aProviderThatRefusesIsReportedOnceWithoutCrashing() {
        refused { canDelete = false }
        refused { deleteResult = false }
        refused { deleteThrows = true }
        refused { accessLost = true }
    }

    @Test fun unavailableStorageIsTriedAgainLater() {
        val file = document("usb.pdsbak")
        start().pick(file)
        provider.unavailable = true
        start().sweep()
        assertTrue(file.exists())
        provider.unavailable = false
        start().sweep()
        assertFalse(file.exists())
    }

    @Test fun aDamagedRecordDeletesNothing() {
        val file = document("a.pdsbak")
        start().pick(file)
        File(home, PendingBackups.RECORD).writeText("not json")
        start().sweep()
        assertTrue(file.exists())
    }

    @Test fun anEmptyFileDatedInTheFutureIsNotTreatedAsNew() {
        val file = document("future.pdsbak", modified = OPENED + 3_600_000)
        start().apply {
            pick(file)
            abandon(uri(file))
        }
        assertTrue(file.exists())
    }

    @Test fun killedJustAsWritingStartedKeepsTheFileAndSaysSo() {
        val file = document("a.pdsbak")
        start().apply {
            pick(file)
            writing(uri(file))
        }
        file.setLastModified(OPENED + 2500) // opening it for writing moved its time
        val next = start()
        next.sweep()
        assertTrue(file.exists())
        assertEquals(1, next.notices().size)
    }

    @Test fun missingNameAndSizeStillRemoveOnlyAProvenNewFile() {
        provider.reportsName = false
        provider.reportsSize = false
        val new = document("new.pdsbak")
        val old = document("old.pdsbak", modified = OPENED - 60_000)
        start().apply {
            pick(new)
            pick(old)
        }
        start().sweep()
        assertFalse(new.exists())
        assertTrue(old.exists())
    }

    @Test fun aTimeThatDisappearsKeepsTheFileAndSaysSo() {
        val file = document("a.pdsbak")
        start().pick(file)
        provider.reportsTime = false
        val next = start()
        next.sweep()
        assertTrue(file.exists())
        assertEquals(1, next.notices().size)
    }

    @Test fun aFileThatCannotBeReadIsNotDeleted() {
        val file = document("a.pdsbak")
        start().pick(file)
        provider.readFails = true
        start().sweep()
        assertTrue(file.exists())
        provider.readFails = false
        start().sweep()
        assertFalse(file.exists())
    }

    @Test fun aRecordThatCannotBeSavedNeitherCrashesNorDeletes() {
        // Directories where the files should go make every save fail, as full storage would.
        File(home, "picker-opened").mkdirs()
        File(home, "${PendingBackups.RECORD}.tmp").mkdirs()
        val file = document("a.pdsbak")
        start().apply {
            pick(file)
            writing(uri(file))
            abandon(uri(file))
        }
        start().sweep()
        assertTrue(file.exists())
    }
}
