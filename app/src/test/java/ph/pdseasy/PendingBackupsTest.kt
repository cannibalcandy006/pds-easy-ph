package ph.pdseasy

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ph.pdseasy.backup.PendingBackups
import java.io.File

// The record of unfinished backups: it reports names and never touches the files.
// Robolectric supplies the real org.json.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class PendingBackupsTest {
    @get:Rule val folder = TemporaryFolder()
    private val home by lazy { folder.newFolder("private") }

    /** A new instance over the same private folder is the app started again. */
    private fun start() = PendingBackups(home)

    @Test fun anInterruptedBackupIsReportedOnceAndItsFileKept() {
        val file = folder.newFile("a.pdsbak").apply { writeText("half") }
        start().begin("a.pdsbak") // then the process dies
        val next = start()
        next.sweep()
        assertEquals(listOf(PendingBackups.incomplete("a.pdsbak")), next.notices())
        assertEquals("half", file.readText())
        next.dismissNotices()
        next.sweep()
        assertTrue(next.notices().isEmpty())
        assertFalse(File(home, PendingBackups.RECORD).exists())
    }

    @Test fun theNameTheStorageGaveIsReported() {
        start().apply { rename(begin("asked.pdsbak"), "given.pdsbak") }
        val next = start()
        next.sweep()
        assertTrue(next.notices().single().contains("given.pdsbak"))
    }

    @Test fun aRunningBackupIsLeftAlone() {
        start().apply {
            begin("a.pdsbak")
            sweep()
            assertTrue(notices().isEmpty())
        }
    }

    @Test fun aFinishedBackupLeavesNothingBehind() {
        start().apply { end(begin("done.pdsbak")) }
        assertFalse(File(home, PendingBackups.RECORD).exists())
    }

    @Test fun aFailureNoticeSurvivesARestart() {
        start().apply { end(begin("a.pdsbak"), "check a.pdsbak") }
        assertEquals(listOf("check a.pdsbak"), start().notices())
    }

    @Test fun aNameThatCannotBeSavedIsRefused() {
        // A directory where the temporary file should go makes every save fail, as full storage would.
        File(home, "${PendingBackups.RECORD}.tmp").mkdirs()
        assertTrue(runCatching { start().begin("a.pdsbak") }.isFailure)
    }

    @Test fun aDamagedRecordDoesNotCrash() {
        File(home, PendingBackups.RECORD).writeText("not json")
        start().apply {
            sweep()
            assertTrue(notices().isEmpty())
        }
    }
}
