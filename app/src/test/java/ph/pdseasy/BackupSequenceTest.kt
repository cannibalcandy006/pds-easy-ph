package ph.pdseasy

import android.net.Uri
import android.os.Looper
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.core.app.ActivityOptionsCompat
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
import ph.pdseasy.ui.BackupScreen

// The order of the screens: folder picker first, then the password, then writing and checking.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BackupSequenceTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val folder = TemporaryFolder()
    private val app: PdsApp = ApplicationProvider.getApplicationContext()

    private class Launch(val requestCode: Int, val contract: Any, val input: Any?)

    private var provider: FolderProvider? = null

    /** Stands in for Android's folder picker. */
    private val launches = mutableListOf<Launch>()
    private val registry = object : ActivityResultRegistry() {
        override fun <I, O> onLaunch(
            requestCode: Int,
            contract: ActivityResultContract<I, O>,
            input: I,
            options: ActivityOptionsCompat?,
        ) {
            launches += Launch(requestCode, contract, input)
        }
    }
    private val owner = object : ActivityResultRegistryOwner {
        override val activityResultRegistry: ActivityResultRegistry = registry
    }

    private fun show() = compose.setContent {
        CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) { BackupScreen(app, onBack = {}) }
    }

    private fun answerPicker(file: Uri?) {
        compose.runOnIdle { registry.dispatchResult(launches.last().requestCode, file) }
    }

    private fun waitFor(matcher: SemanticsMatcher) = compose.waitUntil(30_000) {
        shadowOf(Looper.getMainLooper()).idle()
        compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
    }

    private fun tapCreate() {
        val create = hasText("Create backup") and isEnabled()
        waitFor(create)
        compose.onNode(create).performClick()
        compose.waitForIdle()
    }

    private fun assertNoPasswordField() {
        compose.onAllNodesWithText("Backup password").assertCountEquals(0)
    }

    private fun chosenFolder() = folder.newFolder("chosen").also { provider = FolderProvider.register(it) }

    @Test fun folderThenPasswordThenNewFileAndCheck() {
        runBlocking { app.repository.create("Sample") }
        val chosen = chosenFolder()
        show()
        tapCreate()

        assertTrue(launches.single().contract is ActivityResultContracts.OpenDocumentTree)
        assertNoPasswordField()

        answerPicker(TREE)
        waitFor(hasText("Backup password"))
        assertEquals(0, chosen.listFiles()!!.size)

        compose.onNodeWithText("Backup password").performTextInput("fictional test password")
        compose.onNodeWithText("Type it again").performTextInput("fictional test password")
        compose.onNodeWithText("I understand a forgotten password cannot be recovered")
            .performScrollTo().performClick()
        compose.onNodeWithText("Save backup").performScrollTo().performClick()
        waitFor(hasText("Backup file checked"))

        assertEquals(1, launches.size) // the picker is not opened a second time
        runBlocking {
            chosen.listFiles()!!.single().inputStream().use { app.backups.open(it, "fictional test password") }.use {
                assertEquals(listOf("Sample"), it.items.map { item -> item.name })
            }
        }
        assertTrue(provider!!.deletions.isEmpty())
    }

    @Test fun cancellingThePickerAsksForNoPassword() {
        runBlocking { app.repository.create("Sample") }
        show()
        tapCreate()
        answerPicker(null)
        compose.waitForIdle()
        assertNoPasswordField()
        compose.onNodeWithText("Create backup").assertIsEnabled()
    }

    @Test fun anUnusableFolderIsRefusedBeforeThePassword() {
        runBlocking { app.repository.create("Sample") }
        val chosen = chosenFolder()
        provider!!.supportsCreate = false
        show()
        tapCreate()
        answerPicker(TREE)
        waitFor(hasText("Choose another folder"))
        assertNoPasswordField()
        assertEquals(0, chosen.listFiles()!!.size)
    }

    @Test fun withNoProfilesThePickerCannotBeOpened() {
        show()
        compose.onNodeWithText("Create backup").assertIsNotEnabled()
        assertTrue(launches.isEmpty())
    }
}
