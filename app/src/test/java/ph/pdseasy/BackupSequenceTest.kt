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

// The order of the screens: file picker first, then the password, then writing and checking.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BackupSequenceTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val folder = TemporaryFolder()
    private val app: PdsApp = ApplicationProvider.getApplicationContext()

    private class Launch(val requestCode: Int, val contract: Any, val input: Any?)

    /** Stands in for Android's file picker. */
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

    @Test fun destinationThenPasswordThenSaveAndCheck() {
        runBlocking { app.repository.create("Sample") }
        val file = folder.newFile()
        show()
        tapCreate()

        val picker = launches.single()
        assertTrue(picker.contract is ActivityResultContracts.CreateDocument)
        assertTrue((picker.input as String).matches(Regex("""PDS-Backup-\d{4}-\d{2}-\d{2}\.pdsbak""")))
        assertNoPasswordField()

        answerPicker(Uri.fromFile(file))
        waitFor(hasText("Backup password"))
        assertEquals(0, file.length())

        compose.onNodeWithText("Backup password").performTextInput("fictional test password")
        compose.onNodeWithText("Type it again").performTextInput("fictional test password")
        compose.onNodeWithText("Save backup").performScrollTo().performClick()
        waitFor(hasText("Backup complete"))

        assertEquals(1, launches.size) // the picker is not opened a second time
        runBlocking {
            file.inputStream().use { app.backups.open(it, "fictional test password") }.use {
                assertEquals(listOf("Sample"), it.items.map { item -> item.name })
            }
        }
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

    @Test fun aFileWithContentIsRefusedBeforeThePassword() {
        runBlocking { app.repository.create("Sample") }
        val file = folder.newFile().apply { writeText("an earlier backup") }
        show()
        tapCreate()
        answerPicker(Uri.fromFile(file))
        waitFor(hasText("Not saved"))
        assertNoPasswordField()
        assertEquals("an earlier backup", file.readText())
    }

    @Test fun withNoProfilesThePickerCannotBeOpened() {
        show()
        compose.onNodeWithText("Create backup").assertIsNotEnabled()
        assertTrue(launches.isEmpty())
    }
}
