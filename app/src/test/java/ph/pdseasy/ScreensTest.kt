package ph.pdseasy

import android.os.Looper
import org.robolectric.Shadows.shadowOf
import ph.pdseasy.model.Reference
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ph.pdseasy.ui.EditorViewModel
import ph.pdseasy.ui.Section
import ph.pdseasy.ui.SectionScreen

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScreensTest {
    @get:Rule val compose = createComposeRule()

    private val app: PdsApp = ApplicationProvider.getApplicationContext()

    @Test fun everySectionOpensWithDataAndTypingIsSaved() {
        val id = runBlocking {
            val id = app.repository.create("Sample")
            app.repository.save(sampleProfile(id).copy(photoPath = null))
            id
        }
        val editor = EditorViewModel(app, id)
        var section by mutableStateOf(Section.PERSONAL)
        compose.setContent { SectionScreen(editor, section, onBack = {}, onOpen = {}) }
        compose.waitUntil(5_000) { editor.profile != null }

        Section.entries.forEach {
            section = it
            compose.waitForIdle()
            compose.onNodeWithText(it.title).assertExists()
        }

        section = Section.FAMILY
        compose.waitForIdle()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Add child"))
        compose.onNodeWithText("Add child").performClick()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("NAME of CHILD (full name)"))
        compose.onNodeWithText("NAME of CHILD (full name)").performTextInput("FAKE CHILD")
        compose.runOnIdle { editor.flush() }
        compose.waitUntil(5_000) {
            runBlocking { app.repository.load(id)!!.familyBackground.children.size == 3 }
        }
        assertEquals("FAKE CHILD", runBlocking { app.repository.load(id)!!.familyBackground.children.last().fullName })
    }

    @Test fun referencesStopAtThreeAndRemovingAsksFirst() {
        val id = runBlocking {
            val id = app.repository.create("Limit")
            app.repository.save(app.repository.load(id)!!.copy(references = List(3) { Reference("FAKE $it") }))
            id
        }
        val editor = EditorViewModel(app, id)
        compose.setContent { SectionScreen(editor, Section.REFERENCES, onBack = {}, onOpen = {}) }
        compose.waitUntil(5_000) { editor.profile != null }

        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Add reference"))
        compose.onNodeWithText("Add reference").assertIsNotEnabled()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("1. FAKE 0"))
        compose.onAllNodesWithText("Edit")[0].performClick()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Remove"))
        compose.onNodeWithText("Remove").performClick()
        compose.runOnIdle { assertEquals(3, editor.profile!!.references.size) }
        compose.onNodeWithText("Remove entry").performClick()
        compose.runOnIdle { assertEquals(2, editor.profile!!.references.size) }
    }

    @Test fun editorShowsTheNewNameAfterRename() {
        val id = runBlocking { app.repository.create("Old name") }
        val editor = EditorViewModel(app, id)
        compose.setContent {}
        compose.waitUntil(5_000) { editor.profile != null }
        runBlocking { app.repository.rename(id, "New name") }
        compose.runOnIdle { editor.refreshName() }
        // The test runs on the main thread, so the loader's reply needs the looper to be run.
        compose.waitUntil(5_000) {
            shadowOf(Looper.getMainLooper()).idle()
            editor.profile?.profileName == "New name"
        }
    }
}
