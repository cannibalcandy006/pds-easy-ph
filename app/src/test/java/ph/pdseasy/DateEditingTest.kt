@file:OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)

package ph.pdseasy

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.TextRange
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ph.pdseasy.model.*
import ph.pdseasy.ui.components.Field

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DateEditingTest {
    @get:Rule val compose = createComposeRule()

    private var value by mutableStateOf<String?>(null)
    private var changes = 0

    private fun open(start: String) {
        value = start
        compose.setContent { Field("Date", value, { value = it; changes++ }, Kind.DATE) }
    }

    private val field get() = compose.onNode(hasSetTextAction())
    private fun check(expected: String?) = compose.runOnIdle { assertEquals(expected, value) }

    @Test fun movingTheCursorOrSelectingChangesNothing() {
        // Includes a value the app would not produce itself.
        open("01012000")
        field.performTextInputSelection(TextRange(3))
        field.performTextInputSelection(TextRange(0, 8))
        check("01012000")
        compose.runOnIdle { assertEquals(0, changes) }
    }

    @Test fun aDigitCanBeReplacedInTheMiddle() {
        open("05/11/1990")
        field.performTextInputSelection(TextRange(3, 5))
        field.performTextInput("12")
        check("05/12/1990")
    }

    @Test fun deletingIsNeverUndone() {
        open("05/11/1990")
        field.performTextReplacement("05/11/199")
        check("05/11/199")
        field.performTextReplacement("05/1/199")
        check("05/1/199")
        field.performTextReplacement("0511/1990") // one slash removed
        check("0511/1990")
        field.performTextReplacement("05111990") // the other removed: stays removed
        check("05111990")
        field.performTextReplacement("")
        check(null)
    }

    @Test fun aWholeDateCanBeReplaced() {
        open("05/11/1990")
        field.performTextReplacement("02022002")
        check("02/02/2002")
        field.performTextReplacement("0")
        "3032003".forEach { field.performTextInput(it.toString()) }
        check("03/03/2003")
    }

    @Test fun salaryNeedsNoLetterP() {
        listOf("21877", "21877.00", "21,877.00", "P21,877.00").forEach {
            assertEquals(null, Validation.problem(Kind.AMOUNT, it))
            val notes = Review.notes(Profile("id", "x", workExperience = listOf(WorkExperience(monthlySalary = it))))
            assertEquals(0, notes.count { n -> "MONTHLY SALARY" in n.message })
        }
    }
}
