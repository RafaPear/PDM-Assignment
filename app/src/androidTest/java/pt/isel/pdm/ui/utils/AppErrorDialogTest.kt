package pt.isel.pdm.ui.utils

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.appScaffold.AppErrorDialog
import pt.isel.pdm.app.ui.appScaffold.AppErrorDialogTestTags
import pt.isel.pdm.app.ui.appScaffold.ErrorAlertTestTags
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

private data class TestAppError(
    override val message: String,
    override val severity: Severity = Severity.CRITICAL,
) : AppError

@RunWith(AndroidJUnit4::class)
class AppErrorDialogTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun app_error_dialog_displays_info_severity_and_triggers_dismiss() {
        val error = TestAppError("Definições guardadas.", Severity.INFO)
        var dismissed = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                AppErrorDialog(
                    error = error,
                    onDismissError = { dismissed = true },
                )
            }
        }

        composeTestRule.onNodeWithTag(AppErrorDialogTestTags.INFO_DIALOG).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ErrorAlertTestTags.TITLE).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ErrorAlertTestTags.MESSAGE).assertIsDisplayed()

        composeTestRule.onNodeWithTag(ErrorAlertTestTags.CONFIRM_BUTTON).performClick()
        assertTrue("onDismissError should be called for INFO severity", dismissed)
    }

    @Test
    fun app_error_dialog_displays_warning_severity_and_triggers_dismiss() {
        val error = TestAppError("Chave de API inválida.", Severity.WARNING)
        var dismissed = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                AppErrorDialog(
                    error = error,
                    onDismissError = { dismissed = true },
                )
            }
        }

        composeTestRule.onNodeWithTag(AppErrorDialogTestTags.WARNING_DIALOG).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ErrorAlertTestTags.TITLE).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ErrorAlertTestTags.MESSAGE).assertIsDisplayed()

        composeTestRule.onNodeWithTag(ErrorAlertTestTags.CONFIRM_BUTTON).performClick()
        assertTrue("onDismissError should be called for WARNING severity", dismissed)
    }

    @Test
    fun app_error_dialog_displays_critical_severity_and_finishes_activity() {
        val error = TestAppError("Erro crítico de banco de dados.", Severity.CRITICAL)

        composeTestRule.setContent {
            PDMAssignmentTheme {
                AppErrorDialog(
                    error = error,
                )
            }
        }

        composeTestRule.onNodeWithTag(AppErrorDialogTestTags.CRITICAL_DIALOG).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ErrorAlertTestTags.TITLE).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ErrorAlertTestTags.MESSAGE).assertIsDisplayed()

        composeTestRule.onNodeWithTag(ErrorAlertTestTags.CRITICAL_BUTTON).performClick()
        composeTestRule.waitForIdle()

        assertTrue(
            "Activity should finish on CRITICAL error confirm click",
            composeTestRule.activity.isFinishing
        )
    }
}
