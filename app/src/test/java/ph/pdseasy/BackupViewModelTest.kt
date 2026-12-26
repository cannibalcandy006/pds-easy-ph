package ph.pdseasy

import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import ph.pdseasy.ui.BackupState
import ph.pdseasy.ui.BackupViewModel

// The save step as the screen runs it, with a local file standing in for the picked document.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BackupViewModelTest {
    @get:Rule val folder = TemporaryFolder()
    private val app: PdsApp = ApplicationProvider.getApplicationContext()

    private fun BackupViewModel.await(): BackupState {
        repeat(3000) {
            shadowOf(Looper.getMainLooper()).idle()
            val current = state
            if (current !is BackupState.Working) return current
            Thread.sleep(10)
        }
        error("Timed out")
    }

    @Test fun savesAndChecksABackup() {
        runBlocking { app.repository.create("Sample") }
        val file = folder.newFile()
        val model = BackupViewModel(app)
        model.destinationChosen(Uri.fromFile(file))
        assertTrue(model.await() is BackupState.NewPassword)
        assertEquals(0, file.length()) // nothing is written before the password
        model.save("fictional test password", emptySet())
        assertEquals("Backup complete", (model.await() as BackupState.Finished).title)
        assertTrue(file.length() > 55)
    }

    @Test fun neverWritesOverAFileWithContent() {
        runBlocking { app.repository.create("Sample") }
        val file = folder.newFile().apply { writeText("an earlier backup") }
        val model = BackupViewModel(app)
        model.destinationChosen(Uri.fromFile(file))
        assertEquals("Not saved", (model.await() as BackupState.Finished).title)
        assertEquals("an earlier backup", file.readText())
    }

    @Test fun aFileThatGainedContentAfterItWasChosenIsKept() {
        runBlocking { app.repository.create("Sample") }
        val file = folder.newFile()
        val model = BackupViewModel(app)
        model.destinationChosen(Uri.fromFile(file))
        model.await()
        file.writeText("written by something else")
        model.save("fictional test password", emptySet())
        assertEquals("Not saved", (model.await() as BackupState.Finished).title)
        assertEquals("written by something else", file.readText())
    }
}
