package ph.pdseasy

import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ph.pdseasy.data.PdsDatabase
import ph.pdseasy.data.ProfileRepository
import ph.pdseasy.model.*
import ph.pdseasy.ui.sections.questionsSection

// Every YES/NO question of items 34-40. Sample values are fictional.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class ConditionalAnswersTest {
    @get:Rule val compose = createComposeRule()

    private fun all(q: Questions) = listOf(
        q.q34a, q.q34b, q.q35a, q.q35b, q.q36, q.q37, q.q38a, q.q38b, q.q39, q.q40a, q.q40b, q.q40c,
    )

    private fun answered(yes: Boolean?): Questions {
        fun a(n: String) = Answer(yes, "FAKE $n")
        return Questions(
            a("34a"), a("34b"), a("35a"), a("35b"), "01/01/2000", "FAKE STATUS",
            a("36"), a("37"), a("38a"), a("38b"), a("39"), a("40a"), a("40b"), a("40c"),
        )
    }

    @Test fun theListCoversEveryAnswerInTheModel() {
        val inModel = Questions::class.java.declaredFields.count { it.type == Answer::class.java }
        assertEquals(12, inModel)
        assertEquals(inModel, all(Questions()).size)
    }

    @Test fun noOrUnansweredIsSavedInFullAndExportedWithoutDetails() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), PdsDatabase::class.java)
            .allowMainThreadQueries().build()
        val repo = ProfileRepository(db)
        val id = repo.create("Sample")
        listOf(false, null, true).forEach { yes ->
            val q = answered(yes)
            repo.save(Profile(id, "Sample", questions = q))
            val saved = repo.load(id)!!.questions
            assertEquals(q, saved)
            val out = saved.forExport()
            assertEquals(all(saved).map { it.yes }, all(out).map { it.yes })
            if (yes == true) assertEquals(saved, out) else {
                all(out).forEach { assertNull(it.details) }
                assertNull(out.q35bDateFiled)
                assertNull(out.q35bStatusOfCases)
            }
        }
        db.close()
    }

    @Test fun eachQuestionIsExportedOnItsOwnAnswer() {
        val yes = answered(true)
        all(yes).indices.forEach { n ->
            // Turn only question n to NO.
            fun Answer.no(i: Int) = if (i == n) copy(yes = false) else this
            val q = with(yes) {
                copy(
                    q34a = q34a.no(0), q34b = q34b.no(1), q35a = q35a.no(2), q35b = q35b.no(3), q36 = q36.no(4),
                    q37 = q37.no(5), q38a = q38a.no(6), q38b = q38b.no(7), q39 = q39.no(8), q40a = q40a.no(9),
                    q40b = q40b.no(10), q40c = q40c.no(11),
                )
            }
            val out = q.forExport()
            all(out).forEachIndexed { i, a -> assertEquals(if (i == n) null else all(yes)[i].details, a.details) }
            assertEquals(if (n == 3) null else "01/01/2000", out.q35bDateFiled)
            assertEquals(if (n == 3) null else "FAKE STATUS", out.q35bStatusOfCases)
        }
    }

    @Test fun tappingNoThenYesOnEveryQuestionKeepsWhatWasTyped() {
        var q by mutableStateOf(answered(true))
        compose.setContent {
            // Tall enough for every question to be composed at once.
            LazyColumn(Modifier.requiredHeight(10_000.dp)) { questionsSection(q) { q = it } }
        }
        fun tap(label: String, n: Int) {
            compose.onAllNodesWithText(label)[n].performSemanticsAction(SemanticsActions.OnClick)
            compose.waitForIdle()
        }
        repeat(12) { n ->
            tap("NO", n)
            compose.runOnIdle {
                assertEquals(false, all(q)[n].yes)
                assertEquals(all(answered(true)).map { it.details }, all(q).map { it.details })
                assertEquals("01/01/2000", q.q35bDateFiled)
                assertEquals("FAKE STATUS", q.q35bStatusOfCases)
            }
            tap("YES", n)
            compose.runOnIdle { assertEquals(answered(true), q) }
        }
    }
}
