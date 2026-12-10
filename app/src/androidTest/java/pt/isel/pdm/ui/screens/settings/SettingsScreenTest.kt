package pt.isel.pdm.ui.screens.settings

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.screens.settings.SettingsScreen
import pt.isel.pdm.app.ui.screens.settings.SettingsScreenState
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // TODO need review
    @Test
    fun settings_screen_renders_original_state_with_disabled_save_button() {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                SettingsScreen(
                    state = SettingsScreenState.Original(apiKey = "my-api-key"),
                    onBack = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Save").assertIsNotEnabled()
    }

    // TODO need review
    @Test
    fun editing_api_key_enables_save_button_when_valid() {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                SettingsScreen(
                    state = SettingsScreenState.Modified(apiKey = "new-key"),
                    onBack = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Save").assertIsEnabled()
    }

    // TODO need review
    @Test
    fun clicking_save_button_triggers_onSave_callback() {
        var saveClicked = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                SettingsScreen(
                    state = SettingsScreenState.Modified(apiKey = "valid-key"),
                    onBack = {},
                    onSave = { saveClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Save").performClick()

        assertTrue(saveClicked)
    }
}
