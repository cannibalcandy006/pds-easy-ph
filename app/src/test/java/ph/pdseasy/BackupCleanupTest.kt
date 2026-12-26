package ph.pdseasy

import android.net.Uri
import android.os.Looper
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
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
import ph.pdseasy.backup.PendingBackups
import ph.pdseasy.ui.BackupState
import ph.pdseasy.ui.BackupViewModel

// The screen's own events: Back, the screen closing for good, and a backup that succeeds.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BackupCleanupTest {
    @get:Rule val folder = TemporaryFolder()
    private val app: PdsApp = ApplicationProvider.getApplicationContext()
    private val provider = FakeDocuments()
    private val pending by lazy { PendingBackups(folder.newFolder(), provider) }

    private fun waitFor(done: () -> Boolean) {
        repeat(3000) {
            shadowOf(Looper.getMainLooper()).idle()
            if (done()) return
            Thread.sleep(10)
        }
        fail("Timed out")
    }

    private fun atPasswordStep(model: BackupViewModel): java.io.File {
        runBlocking { app.repository.create("Sample") }
        model.pickerOpened()
        val file = folder.newFile()
        model.destinationChosen(Uri.fromFile(file))
        waitFor { model.state is BackupState.NewPassword }
        return file
    }

    @Test fun backOnThePasswordScreenRemovesTheEmptyFile() {
        val model = BackupViewModel(app, pending)
        val file = atPasswordStep(model)
        model.reset()
        waitFor { !file.exists() }
    }

    @Test fun closingTheScreenForGoodRemovesTheEmptyFile() {
        val store = ViewModelStore()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>) = BackupViewModel(app, pending) as T
        }
        val model = ViewModelProvider(store, factory)[BackupViewModel::class.java]
        val file = atPasswordStep(model)
        store.clear()
        waitFor { !file.exists() }
    }

    @Test fun aFinishedBackupSurvivesBackAndTheNextStart() {
        val model = BackupViewModel(app, pending)
        val file = atPasswordStep(model)
        model.save("fictional test password", emptySet())
        waitFor { model.state is BackupState.Finished }
        model.reset()
        pending.sweep()
        assertTrue(file.length() > 55)
        assertTrue(provider.deleted.isEmpty())
    }

    @Test fun aRefusalIsShownOnTheScreen() {
        provider.canDelete = false
        val model = BackupViewModel(app, pending)
        val file = atPasswordStep(model)
        model.reset()
        waitFor { model.notices.isNotEmpty() }
        assertTrue(file.exists())
        model.dismissNotices()
        waitFor { model.notices.isEmpty() }
    }

    @Test fun aChosenFileThatVanishesIsNotReportedAsSaved() {
        val model = BackupViewModel(app, pending)
        val file = atPasswordStep(model)
        file.delete()
        model.save("fictional test password", emptySet())
        waitFor { model.state is BackupState.Finished }
        assertNotEquals("Backup complete", (model.state as BackupState.Finished).title)
        assertFalse(file.exists())
    }
}
