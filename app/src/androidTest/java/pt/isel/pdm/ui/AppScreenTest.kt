package pt.isel.pdm.ui

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.appScaffold.AppScreen
import pt.isel.pdm.app.ui.appScaffold.AppScreenTestTags
import pt.isel.pdm.app.ui.appScaffold.ErrorAlertTestTags
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

private data class TestError(
    override val message: String,
    override val severity: Severity,
) : AppError

@RunWith(AndroidJUnit4::class)
class AppScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun app_screen_displays_title_and_content_when_no_error() {
        val titleText = "Settings"
        val contentText = "Content Screen"

        composeTestRule.setContent {
            PDMAssignmentTheme {
                AppScreen(
                    title = titleText,
                    onBack = {},
                ) {
                    Text(contentText)
                }
            }
        }

        composeTestRule.onNodeWithTag(AppScreenTestTags.TOP_BAR_TITLE).assertIsDisplayed()
        composeTestRule.onNodeWithText(titleText).assertIsDisplayed()
        composeTestRule.onNodeWithText(contentText).assertIsDisplayed()
    }

    @Test
    fun app_screen_does_not_display_title_when_blank() {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                AppScreen(
                    title = "",
                    onBack = {},
                ) {
                    Text("Content Screen")
                }
            }
        }

        composeTestRule.onNodeWithTag(AppScreenTestTags.TOP_BAR_TITLE).assertDoesNotExist()
    }

    @Test
    fun app_screen_clicking_back_button_triggers_onBack() {
        var backClicked = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                AppScreen(
                    title = "Settings",
                    onBack = { backClicked = true },
                ) {
                    Text("Content")
                }
            }
        }

        composeTestRule.onNodeWithTag(AppScreenTestTags.BACK_BUTTON)
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()

        assertTrue(backClicked)
    }

    @Test
    fun app_screen_disables_back_button_when_isBackEnabled_is_false() {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                AppScreen(
                    title = "Settings",
                    onBack = {},
                    isBackEnabled = false,
                ) {
                    Text("Content")
                }
            }
        }

        composeTestRule.onNodeWithTag(AppScreenTestTags.BACK_BUTTON).assertIsNotEnabled()
    }

    @Test
    fun app_screen_clicking_drawer_button_triggers_onOpenDrawer() {
        var drawerOpened = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                AppScreen(
                    title = "Chat",
                    onOpenDrawer = { drawerOpened = true },
                ) {
                    Text("Content")
                }
            }
        }

        composeTestRule.onNodeWithTag(AppScreenTestTags.DRAWER_BUTTON)
            .assertIsDisplayed()
            .performClick()

        assertTrue(drawerOpened)
    }

    @Test
    fun app_screen_displays_error_alert_dialog_and_dismisses_when_error_provided() {
        val titleText = "Chat"
        val errorMessage = "ERROR"
        var dismissed = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                AppScreen(
                    title = titleText,
                    error = TestError(errorMessage, Severity.WARNING),
                    onDismissError = { dismissed = true },
                    onBack = {},
                ) {
                    Text("Chat Content")
                }
            }
        }

        composeTestRule.onNodeWithTag(ErrorAlertTestTags.MESSAGE).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ErrorAlertTestTags.CONFIRM_BUTTON).performClick()
        assertTrue(dismissed)
    }
}
