package ph.pdseasy

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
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
import ph.pdseasy.ui.components.Field
import ph.pdseasy.ui.components.keyboardFor

// Sample values are fictional.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FormCorrectionsTest {
    @get:Rule val compose = createComposeRule()

    private val app: PdsApp = ApplicationProvider.getApplicationContext()

    private fun open(profile: (String) -> Profile, section: Section): EditorViewModel {
        val id = runBlocking {
            val id = app.repository.create("Sample")
            app.repository.save(profile(id))
            id
        }
        val editor = EditorViewModel(app, id)
        compose.setContent { SectionScreen(editor, section, onBack = {}, onOpen = {}) }
        compose.waitUntil(5_000) { editor.profile != null }
        return editor
    }

    private fun scrollTo(text: String) = compose.onNode(hasScrollAction()).performScrollToNode(hasText(text))

    @Test fun eligibilityHeadingIsTheMainFormWording() {
        open({ Profile(it, "Sample") }, Section.ELIGIBILITY)
        compose.onNodeWithText(
            "27. CAREER SERVICE/ RA 1080 (BOARD/ BAR) UNDER SPECIAL LAWS/ CES/ CSEE BARANGAY ELIGIBILITY / DRIVER'S LICENSE",
        ).assertExists()
    }

    @Test fun declarationAndSigningReminderAreShown() {
        open({ Profile(it, "Sample") }, Section.DECLARATION)
        // Copied from cell C4!C55 of the official workbook, spacing collapsed.
        val official = "I declare under oath that I have personally accomplished this Personal Data Sheet which is a true, correct, and complete statement pursuant to the provisions of pertinent laws, rules, and regulations of the Republic of the Philippines. I authorize the agency head/authorized representative to verify/validate the contents stated herein. I agree that any misrepresentation made in this document and its attachments shall cause the filing of administrative/criminal case/s against me."
        scrollTo(official)
        compose.onNodeWithText(official).assertExists()
        scrollTo("The official Guide requires your e-signature or digital certificate and the date of accomplishment at the bottom of every page. Check each page before you submit it.")
    }

    @Test fun reviewNamesEachMissingEducationLevelAndAddsNothing() {
        val p = Profile("id", "Sample", educationalBackground = listOf(Education(Level.COLLEGE, "SAMPLE SCHOOL")))
        val missing = Review.notes(p).filter { "no entry yet" in it.message }.map { it.message.substringBefore(':') }
        assertEquals(listOf("ELEMENTARY", "SECONDARY", "VOCATIONAL / TRADE COURSE", "GRADUATE STUDIES"), missing)
        assertEquals(1, p.educationalBackground.size)
        val all = p.copy(educationalBackground = Level.entries.map { Education(it) })
        assertTrue(Review.notes(all).none { "no entry yet" in it.message })
        assertEquals(5, Review.notes(Profile("id", "Empty")).count { "no entry yet" in it.message })
    }

    @Test fun emailIsKeptExactlyAsTyped() {
        var value by mutableStateOf<String?>(null)
        compose.setContent { Field("Email", value, { value = it }, Kind.EMAIL) }
        compose.onNode(hasSetTextAction()).performTextInput("juan.Sample@example.com")
        compose.runOnIdle { assertEquals("juan.Sample@example.com", value) }
        listOf(Kind.EMAIL, Kind.CONTACT).forEach {
            assertEquals(KeyboardCapitalization.None, keyboardFor(it).capitalization)
            assertEquals(false, keyboardFor(it).autoCorrectEnabled)
        }
    }

    @Test fun numbersAndDatesOpenNumberKeyboards() {
        assertEquals(KeyboardType.Number, keyboardFor(Kind.DATE).keyboardType)
        assertEquals(KeyboardType.Number, keyboardFor(Kind.YEAR).keyboardType)
        assertEquals(KeyboardType.Decimal, keyboardFor(Kind.NUMBER).keyboardType)
        assertEquals(KeyboardType.Phone, keyboardFor(Kind.ID_NUMBER).keyboardType)
        assertEquals(ImeAction.Next, keyboardFor(Kind.TEXT).imeAction)
    }

    @Test fun datesCanBeFinishedWithDigitsOnly() {
        assertEquals("01/01/2", Validation.typeDate("01/01", "01/012"))
        assertEquals("01/0", Validation.typeDate("01", "010"))
        assertEquals("05/11/1990", Validation.typeDate("", "05111990"))
        assertEquals("01/0", Validation.typeDate("01/", "01/0"))
        assertEquals("01", Validation.typeDate("01/", "01")) // deleting is not undone
        assertEquals("1/5", Validation.typeDate("1/", "1/5")) // hand-typed forms stay as typed
        assertEquals("N/A", Validation.typeDate("N/", "N/A"))
    }

    @Test fun presentIsOfferedForAnOngoingJob() {
        var value by mutableStateOf<String?>(null)
        compose.setContent { Field("To", value, { value = it }, Kind.DATE_OR_PRESENT) }
        compose.onNodeWithText("Present").performClick()
        compose.runOnIdle { assertEquals("Present", value) }
    }

    @Test fun pressingEnterAddsNoLineBreak() {
        var value by mutableStateOf<String?>("SAMPLE")
        compose.setContent { Field("Title", value, { value = it }, long = true) }
        val field = compose.onNode(hasSetTextAction())
        field.performTextInput("\n")
        compose.runOnIdle { assertEquals("SAMPLE", value) }
        field.performTextReplacement("FIRST\nSECOND")
        compose.runOnIdle { assertEquals("FIRST SECOND", value) }
    }

    @Test fun lineBreaksSavedEarlierAreNotRemoved() {
        var value by mutableStateOf<String?>("ONE\nTWO")
        compose.setContent { Field("Title", value, { value = it }, long = true) }
        compose.onNode(hasSetTextAction()).performTextReplacement("ONE\nTWO THREE")
        compose.runOnIdle { assertEquals("ONE\nTWO THREE", value) }
        val shown = compose.onNode(hasSetTextAction()).fetchSemanticsNode().config[SemanticsProperties.EditableText]
        assertEquals("ONE\nTWO THREE", shown.text)
    }

    @Test fun detailsAreKeptForNoButNotExported() {
        val q = Questions(q35b = Answer(false, "FAKE DETAILS"), q35bDateFiled = "01/01/2000", q35bStatusOfCases = "FAKE", q36 = Answer(true, "KEPT"))
        val out = q.forExport()
        assertNull(out.q35b.details)
        assertNull(out.q35bDateFiled)
        assertNull(out.q35bStatusOfCases)
        assertEquals("KEPT", out.q36.details)
        assertEquals("FAKE DETAILS", q.q35b.details)
        assertEquals("FAKE DETAILS", q.copy(q35b = q.q35b.copy(yes = true)).forExport().q35b.details)
    }

    @Test fun answeringNoThenYesBringsBackTheDetails() {
        val editor = open({ Profile(it, "Sample", questions = Questions(q34a = Answer(true, "FAKE DETAILS"))) }, Section.QUESTIONS)
        scrollTo("If Yes, give details")
        compose.onNodeWithText("FAKE DETAILS").assertExists()
        compose.onAllNodesWithText("NO")[0].performClick()
        compose.onNodeWithText("FAKE DETAILS").assertDoesNotExist()
        compose.runOnIdle { editor.flush() }
        compose.waitUntil(5_000) { runBlocking { app.repository.load(editor.profile!!.id)!!.questions.q34a.yes == false } }
        assertEquals("FAKE DETAILS", runBlocking { app.repository.load(editor.profile!!.id)!!.questions.q34a.details })
        compose.onAllNodesWithText("YES")[0].performClick()
        compose.onNodeWithText("FAKE DETAILS").assertExists()
    }

    @Test fun openingEverySectionDoesNotChangeEarlierData() {
        // Values a Build #23 profile may hold: lower case, line breaks, odd dates, hidden details.
        fun old(id: String) = sampleProfile(id).copy(
            photoPath = null,
            personalInformation = PersonalInformation(emailAddress = "Juan@Example.com", dateOfBirth = "1/5/2000", tinNo = "ABC 1"),
            workExperience = listOf(WorkExperience(to = "PRESENT", positionTitle = "LINE\nTWO", monthlySalary = "P1,000.00")),
            questions = Questions(q36 = Answer(false, "OLD")),
        )
        val id = runBlocking {
            val id = app.repository.create("Sample")
            app.repository.save(old(id))
            id
        }
        val editor = EditorViewModel(app, id)
        var section by mutableStateOf(Section.PERSONAL)
        compose.setContent { SectionScreen(editor, section, onBack = {}, onOpen = {}) }
        compose.waitUntil(5_000) { editor.profile != null }
        Section.entries.forEach {
            section = it
            compose.waitForIdle()
        }
        compose.runOnIdle { editor.flush() }
        compose.waitForIdle()
        assertEquals(old(id), editor.profile)
        assertEquals(old(id), runBlocking { app.repository.load(id) })
    }
}
