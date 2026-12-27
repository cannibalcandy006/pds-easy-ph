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
        start().apply { writing(begin("a.pdsbak"), "a.pdsbak") } // then the process dies
        val next = start()
        next.sweep()
        assertEquals(listOf(PendingBackups.incomplete("a.pdsbak")), next.notices())
        assertEquals("half", file.readText())
        next.dismissNotices(next.notices())
        next.sweep()
        assertTrue(next.notices().isEmpty())
        assertFalse(File(home, PendingBackups.RECORD).exists())
    }

    @Test fun theNameTheStorageGaveIsReported() {
        start().apply { writing(begin("asked.pdsbak"), "given.pdsbak") }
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

    @Test fun aBackupStoppedBeforeWritingIsReportedWithoutRemovalAdvice() {
        start().begin("a.pdsbak")
        val next = start()
        next.sweep()
        assertEquals(listOf(PendingBackups.interrupted("a.pdsbak")), next.notices())
        assertFalse(next.notices().single().contains("delete"))
    }

    @Test fun moreThanFiveWarningsAreAllKeptUntilDismissed() {
        start().apply { repeat(20) { end(begin("$it.pdsbak"), "warning $it") } }
        repeat(20) { start().begin("stopped-$it.pdsbak") }
        val next = start()
        next.sweep()
        next.sweep()
        assertEquals(40, start().notices().size)
    }

    @Test fun dismissingKeepsAWarningThatWasNotShown() {
        val records = start()
        records.end(records.begin("a.pdsbak"), "first")
        val shown = records.notices()
        records.end(records.begin("b.pdsbak"), "second")
        records.dismissNotices(shown)
        assertEquals(listOf("second"), start().notices())
    }

    @Test fun aWarningThatCannotBeSavedIsStillReportedLater() {
        val records = start()
        val id = records.begin("a.pdsbak")
        val blocker = File(home, "${PendingBackups.RECORD}.tmp").apply { mkdirs() }
        records.end(id, "lost on full storage")
        blocker.delete()
        val next = start()
        next.sweep()
        assertEquals(listOf(PendingBackups.interrupted("a.pdsbak")), next.notices())
    }

    @Test fun aDamagedRecordIsItselfReportedUntilDismissed() {
        File(home, PendingBackups.RECORD).writeText("not json")
        start().apply {
            sweep()
            assertEquals(listOf(PendingBackups.UNREADABLE), notices())
            end(begin("a.pdsbak"), "another")
        }
        val next = start()
        assertEquals(listOf(PendingBackups.UNREADABLE, "another"), next.notices())
        next.dismissNotices(next.notices())
        assertTrue(start().notices().isEmpty())
    }
}
