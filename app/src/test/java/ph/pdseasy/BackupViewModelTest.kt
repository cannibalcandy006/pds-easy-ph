package ph.pdseasy

import android.os.Looper
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import org.junit.After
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
import java.io.File

private const val PASSWORD = "fictional test password"

// The save step as the screen runs it, against a storage provider over a local folder.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BackupViewModelTest {
    @get:Rule val temporary = TemporaryFolder()
    private val app: PdsApp = ApplicationProvider.getApplicationContext()
    private val folder by lazy { temporary.newFolder("chosen") }
    private val provider by lazy { FolderProvider.register(folder) }
    private val home by lazy { temporary.newFolder("private") }
    private val pending by lazy { PendingBackups(home) }
    private val old by lazy { File(folder, "old.pdsbak").apply { writeText("an earlier backup") } }

    private val models = mutableListOf<BackupViewModel>()

    private fun model(records: PendingBackups = pending) = BackupViewModel(app, records).also { models += it }

    /**
     * No test may end with work still on its way to the main thread. Robolectric would drop it, and Compose tests
     * running later in the same process would then never become idle.
     */
    @After fun finishBackgroundWork() {
        repeat(3000) {
            shadowOf(Looper.getMainLooper()).idle()
            if (models.all { it.viewModelScope.coroutineContext.job.children.none() }) return
            Thread.sleep(10)
        }
        error("Background work did not finish")
    }

    /** After every scenario: nothing deleted, and the file that was already there unchanged. */
    @After fun existingFilesAreUntouched() {
        assertTrue(provider.deletions.isEmpty())
        assertEquals("an earlier backup", old.readText())
        assertTrue(provider.created.all { it.exists() })
    }

    private fun BackupViewModel.await(): BackupState {
        repeat(3000) {
            shadowOf(Looper.getMainLooper()).idle()
            val current = state
            if (current !is BackupState.Working) return current
            Thread.sleep(10)
        }
        error("Timed out")
    }

    private fun atPasswordStep(store: ViewModelStore = ViewModelStore()): BackupViewModel {
        runBlocking { app.repository.create("Sample") }
        old
        provider
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>) = model() as T
        }
        val model = ViewModelProvider(store, factory)[BackupViewModel::class.java]
        model.destinationChosen(TREE)
        assertTrue(model.await() is BackupState.NewPassword)
        return model
    }

    private fun BackupViewModel.saved(): BackupState.Finished {
        save(PASSWORD, emptySet())
        return await() as BackupState.Finished
    }

    /** The result names the file left behind, and so does the notice after leaving the screen. */
    private fun reports(model: BackupViewModel, message: (String) -> String) {
        val result = model.saved()
        assertEquals("Not saved", result.title)
        val expected = message(provider.created.single().name)
        assertEquals(expected, result.message)
        assertEquals(listOf(expected), pending.notices())
    }

    private fun assertNoRemovalAdvice(text: String) {
        assertTrue(text.contains("o backup data was written"))
        assertFalse(text.contains("delete it yourself"))
        assertFalse(text.contains("remove it"))
    }

    /** Nothing can be said about whether a file exists, so only the requested name is given. */
    private fun reportsUnconfirmed(model: BackupViewModel) {
        val result = model.saved()
        assertEquals("Not saved", result.title)
        assertNoRemovalAdvice(result.message)
        assertTrue(result.message.contains("may or may not be"))
        assertTrue(result.message.contains("\"PDS-Backup-"))
        assertEquals(listOf(result.message), pending.notices())
        assertTrue(provider.writeModes.isEmpty())
    }

    @Test fun savesANewFileAndChecksIt() {
        val model = atPasswordStep()
        assertTrue(provider.created.isEmpty()) // no file before the password
        val result = model.saved()
        assertEquals("Backup file checked", result.title)
        assertTrue(result.message.contains("does not mean a cloud upload has finished"))
        val file = provider.created.single()
        assertTrue(file.name.matches(Regex("""PDS-Backup-\d{4}-\d{2}-\d{2}-\d{6}-[0-9a-f]{6}\.pdsbak""")))
        assertTrue(result.message.contains(file.name))
        runBlocking { file.inputStream().use { app.backups.open(it, PASSWORD) }.close() }
        assertTrue(pending.notices().isEmpty())
        assertFalse(File(home, PendingBackups.RECORD).exists())
    }

    @Test fun backOnThePasswordScreenCreatesNoFile() {
        val model = atPasswordStep()
        model.reset()
        assertEquals(BackupState.Start, model.state)
        assertTrue(provider.created.isEmpty())
    }

    @Test fun closingTheScreenCreatesNoFile() {
        val store = ViewModelStore()
        atPasswordStep(store)
        store.clear()
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(provider.created.isEmpty())
    }

    @Test fun cancellingTheFolderPickerDoesNothing() {
        old
        provider
        val model = model()
        model.destinationChosen(null)
        assertEquals(BackupState.Start, model.state)
    }

    @Test fun anUnusableFolderIsRejectedBeforeThePassword() {
        old
        provider.supportsCreate = false
        val model = model()
        model.destinationChosen(TREE)
        assertEquals("Choose another folder", (model.await() as BackupState.Finished).title)
        assertTrue(provider.created.isEmpty())
    }

    @Test fun anExistingFileHandedBackIsNeverWrittenOrSuggestedForRemoval() {
        val model = atPasswordStep()
        provider.returnExisting = old.name
        reportsUnconfirmed(model)
        assertFalse(pending.notices().single().contains(old.name))
    }

    @Test fun aNullResultFromCreationLeavesANeutralNotice() {
        val model = atPasswordStep()
        provider.returnNothing = true
        reportsUnconfirmed(model)
    }

    @Test fun anUnexpectedAuthorityLeavesANeutralNoticeAndTheFileAlone() {
        val model = atPasswordStep()
        provider.returnedAuthority = "somewhere.else"
        reportsUnconfirmed(model)
        assertEquals(0, provider.created.single().length())
    }

    @Test fun aFailedCreationLeavesANeutralNotice() {
        val model = atPasswordStep()
        provider.createFails = true
        reportsUnconfirmed(model)
    }

    @Test fun aNewFileThatFailsItsCheckIsKeptAndNotSuggestedForRemoval() {
        val model = atPasswordStep()
        provider.reportsSize = false
        reportsUnconfirmed(model)
        assertTrue(provider.created.single().exists())
    }

    @Test fun contentFoundOnOpeningIsKeptAndNotSuggestedForRemoval() {
        val model = atPasswordStep()
        provider.contentAtOpen = "arrived late"
        reports(model, PendingBackups::notOpened)
        assertNoRemovalAdvice(pending.notices().single())
        assertFalse(pending.notices().single().contains("left empty"))
        assertEquals("arrived late", provider.created.single().readText())
    }

    @Test fun aFailureBeforeTheFirstByteSaysNothingWasWritten() {
        val id = runBlocking { app.repository.create("No photo file") }
        val model = atPasswordStep()
        runBlocking { app.repository.save(app.repository.load(id)!!.copy(photoPath = "missing")) }
        reports(model, PendingBackups::untouched)
        assertEquals(0, provider.created.single().length())
    }

    @Test fun aFailedWriteKeepsTheFileAndReportsItAsIncomplete() {
        val model = atPasswordStep()
        provider.writeFails = true
        reports(model, PendingBackups::incomplete)
    }

    @Test fun noFileIsCreatedIfItsNameCannotBeRecorded() {
        val model = atPasswordStep()
        File(home, "${PendingBackups.RECORD}.tmp").mkdirs()
        assertEquals("Not saved", model.saved().title)
        assertTrue(provider.created.isEmpty())
    }

    @Test fun dismissingRemovesTheWarningsShown() {
        old
        provider
        PendingBackups(home).apply { repeat(7) { end(begin("$it.pdsbak"), "warning $it") } }
        val model = model()
        waitUntil { model.notices.size == 7 }
        model.dismissNotices()
        waitUntil { model.notices.isEmpty() }
        assertTrue(PendingBackups(home).notices().isEmpty())
    }

    private fun waitUntil(done: () -> Boolean) {
        repeat(3000) {
            shadowOf(Looper.getMainLooper()).idle()
            if (done()) return
            Thread.sleep(10)
        }
        fail("Timed out")
    }

    @Test fun anInterruptedBackupIsShownAtTheNextStartAndItsFileKept() {
        old
        provider
        val half = File(folder, "half.pdsbak").apply { writeText("PDSEZBAK half") }
        PendingBackups(home).apply { writing(begin(half.name)) } // then the process dies
        val model = model(PendingBackups(home))
        repeat(3000) {
            shadowOf(Looper.getMainLooper()).idle()
            if (model.notices.isEmpty()) Thread.sleep(10)
        }
        assertEquals(PendingBackups.incomplete(half.name), model.notices.single())
        assertEquals("PDSEZBAK half", half.readText())
    }
}
