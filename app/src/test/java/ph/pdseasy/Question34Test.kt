package ph.pdseasy

import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ph.pdseasy.model.*
import ph.pdseasy.ui.EditorViewModel
import ph.pdseasy.ui.Section
import ph.pdseasy.ui.SectionScreen
import ph.pdseasy.ui.sections.questionsSection

// Item 34: a (third degree) and b (fourth degree) are independent. Sample values are fictional.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Question34Test {
    @get:Rule val compose = createComposeRule()

    private val app: PdsApp = ApplicationProvider.getApplicationContext()
    private var q by mutableStateOf(Questions())

    private fun showQuestions() = compose.setContent {
        // Tall enough for both parts of item 34 and their detail fields to be composed.
        LazyColumn(Modifier.requiredHeight(10_000.dp)) { questionsSection(q) { q = it } }
    }

    /** part 0 is item 34 a, part 1 is item 34 b. */
    private fun tap(label: String, part: Int) {
        compose.onAllNodesWithText(label)[part].performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    private fun type(field: Int, text: String) {
        compose.onAllNodes(hasSetTextAction())[field].performTextInput(text)
        compose.waitForIdle()
    }

    private fun detailFields() = compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size

    @Test fun aOnlyBOnlyBothOrNeitherCanBeSelected() {
        showQuestions()
        // Neither, not yet answered.
        compose.runOnIdle { assertEquals(Answer() to Answer(), q.q34a to q.q34b) }
        assertEquals(0, detailFields())

        tap("YES", 0)
        compose.runOnIdle { assertEquals(true to null, q.q34a.yes to q.q34b.yes) }
        assertEquals(1, detailFields())

        tap("YES", 1)
        compose.runOnIdle { assertEquals(true to true, q.q34a.yes to q.q34b.yes) }
        assertEquals(2, detailFields())

        tap("NO", 0)
        compose.runOnIdle { assertEquals(false to true, q.q34a.yes to q.q34b.yes) }
        assertEquals(1, detailFields())

        tap("NO", 1)
        compose.runOnIdle { assertEquals(false to false, q.q34a.yes to q.q34b.yes) }
        assertEquals(0, detailFields())
    }

    @Test fun eachPartHasItsOwnDetailsAndUncheckingOneKeepsTheOther() {
        showQuestions()
        tap("YES", 0)
        tap("YES", 1)
        type(0, "FAKE A")
        type(1, "FAKE B")
        val both = Answer(true, "FAKE A") to Answer(true, "FAKE B")
        compose.runOnIdle { assertEquals(both, q.q34a to q.q34b) }

        // Tapping a selected answer again clears it.
        tap("YES", 0)
        compose.runOnIdle { assertEquals(Answer(null, "FAKE A") to both.second, q.q34a to q.q34b) }
        compose.onNodeWithText("FAKE B").assertExists()
        tap("YES", 0)
        compose.runOnIdle { assertEquals(both, q.q34a to q.q34b) }

        tap("YES", 1)
        compose.runOnIdle { assertEquals(both.first to Answer(null, "FAKE B"), q.q34a to q.q34b) }
        compose.onNodeWithText("FAKE A").assertExists()
        tap("YES", 1)
        compose.runOnIdle { assertEquals(both, q.q34a to q.q34b) }
    }

    @Test
    @Config(qualifiers = "w411dp-h2000dp")
    fun bothAnswersSurviveChangingPagesAndReopening() {
        val id = runBlocking { app.repository.create("Sample") }
        val editor = EditorViewModel(app, id)
        var section by mutableStateOf(Section.QUESTIONS)
        var shown by mutableStateOf(editor)
        compose.setContent { SectionScreen(shown, section, onBack = {}, onOpen = {}) }
        compose.waitUntil(5_000) { editor.profile != null }
        tap("YES", 0)
        tap("YES", 1)
        type(0, "FAKE A")
        type(1, "FAKE B")

        section = Section.DECLARATION
        compose.waitForIdle()
        section = Section.QUESTIONS
        compose.waitForIdle()
        compose.onNodeWithText("FAKE A").assertExists()
        compose.onNodeWithText("FAKE B").assertExists()

        editor.flush()
        val expected = Answer(true, "FAKE A") to Answer(true, "FAKE B")
        compose.waitUntil(5_000) {
            runBlocking { app.repository.load(id)!!.questions.let { it.q34a to it.q34b } == expected }
        }
        // A new editor reads the saved profile again, as when the profile is opened again.
        val reopened = EditorViewModel(app, id)
        shown = reopened
        compose.waitUntil(5_000) { reopened.profile != null }
        compose.waitForIdle()
        assertEquals(expected, reopened.profile!!.questions.let { it.q34a to it.q34b })
        compose.onNodeWithText("FAKE A").assertExists()
        compose.onNodeWithText("FAKE B").assertExists()
    }

    // There is no PDF export yet. This covers the data a future export is given.
    @Test fun exportDataMatchesEachCombination() {
        listOf(true to false, false to true, true to true, false to false).forEach { (a, b) ->
            val out = Questions(q34a = Answer(a, "FAKE A"), q34b = Answer(b, "FAKE B")).forExport()
            assertEquals(Answer(a, "FAKE A".takeIf { a }), out.q34a)
            assertEquals(Answer(b, "FAKE B".takeIf { b }), out.q34b)
        }
    }
}
