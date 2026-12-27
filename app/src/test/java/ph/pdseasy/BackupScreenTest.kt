package ph.pdseasy

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ph.pdseasy.backup.PhotoIssue
import ph.pdseasy.ui.NewPasswordStep

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class BackupScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun passwordMustBeLongRepeatedAndMissingPhotosAccepted() {
        var result: Pair<String, Set<String>>? = null
        compose.setContent {
            Column {
                NewPasswordStep(1, listOf(PhotoIssue("x", "Sample", false))) { p, w -> result = p to w }
            }
        }
        val button = compose.onNodeWithText("Save backup")
        button.assertIsNotEnabled()
        compose.onNodeWithText("Backup password").performTextInput("abcdefghij")
        compose.onNodeWithText("Type it again").performTextInput("abcdefghi")
        button.assertIsNotEnabled()
        compose.onNodeWithText("Type it again").performTextInput("j")
        button.assertIsNotEnabled()
        compose.onNodeWithText("Back up without these photos").performClick()
        button.assertIsNotEnabled() // until the warning about a forgotten password is acknowledged
        compose.onNodeWithText("I understand a forgotten password cannot be recovered").performClick()
        button.assertIsEnabled()
        button.performClick()
        compose.runOnIdle { assertEquals("abcdefghij" to setOf("x"), result) }
    }
}
