package pt.isel.pdm.ui.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.appScaffold.ErrorAlert
import pt.isel.pdm.app.ui.appScaffold.ErrorAlertTestTags
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

@RunWith(AndroidJUnit4::class)
class ErrorAlertTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun error_alert_displays_title_message_and_confirm_button() {
        val testTitle = "Aviso"
        val testMessage = "Operação concluída com sucesso."
        val confirmText = "Entendido"
        var confirmed = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ErrorAlert(
                    title = testTitle,
                    message = testMessage,
                    icon = Icons.Default.Info,
                    iconTint = MaterialTheme.colorScheme.primary,
                    confirmButtonText = confirmText,
                    onConfirm = { confirmed = true },
                )
            }
        }

        composeTestRule.onNodeWithTag(ErrorAlertTestTags.TITLE).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ErrorAlertTestTags.MESSAGE).assertIsDisplayed()
        composeTestRule.onNodeWithText(testTitle).assertIsDisplayed()
        composeTestRule.onNodeWithText(testMessage).assertIsDisplayed()

        composeTestRule.onNodeWithTag(ErrorAlertTestTags.CONFIRM_BUTTON).performClick()
        assertTrue(confirmed)
    }

    @Test
    fun error_alert_displays_critical_button_and_triggers_onConfirm() {
        val testTitle = "Aviso"
        val testMessage = "Operação concluída com sucesso."
        val confirmText = "Entendido"
        var confirmed = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ErrorAlert(
                    title = testTitle,
                    message = testMessage,
                    icon = Icons.Default.Info,
                    iconTint = MaterialTheme.colorScheme.primary,
                    confirmButtonText = confirmText,
                    isCriticalButton = true,
                    onConfirm = { confirmed = true },
                )
            }
        }

        composeTestRule.onNodeWithTag(ErrorAlertTestTags.CRITICAL_BUTTON)
            .assertIsDisplayed()
            .performClick()

        assertTrue(confirmed)
    }
}
