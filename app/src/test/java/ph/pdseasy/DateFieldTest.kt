package ph.pdseasy

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextRange
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ph.pdseasy.model.Kind
import ph.pdseasy.ui.components.Field

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DateFieldTest {
    @get:Rule val compose = createComposeRule()

    @Test fun cursorStaysAtTheEndWhenSlashesAreAdded() {
        var value by mutableStateOf<String?>(null)
        compose.setContent { Field("Date", value, { value = it }, Kind.DATE) }
        val field = compose.onNode(hasSetTextAction())
        "01012000".forEach { field.performTextInput(it.toString()) }
        compose.runOnIdle { assertEquals("01/01/2000", value) }
        val selection = field.fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange]
        assertEquals(TextRange(10), selection)
    }
}
