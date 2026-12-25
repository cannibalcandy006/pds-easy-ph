package ph.pdseasy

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
}
