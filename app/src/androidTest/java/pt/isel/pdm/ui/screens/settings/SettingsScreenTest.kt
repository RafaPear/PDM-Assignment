package pt.isel.pdm.ui.screens.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.appScaffold.AppScreenTestTags
import pt.isel.pdm.app.ui.screens.settings.SettingsScreen
import pt.isel.pdm.app.ui.screens.settings.SettingsScreenState
import pt.isel.pdm.app.ui.screens.settings.SettingsScreenTestTags
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.utils.LoadingPageTestTags
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    private companion object {
        const val API_KEY = "my-api-key"
        const val SNACKBAR_DISMISS_TIME_MS = 10_000L
    }

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun setScreenContent(
        state: SettingsScreenState,
        onBack: () -> Unit = {},
        onApiKeyChange: (String) -> Unit = {},
        onSave: () -> Unit = {},
        onSaveErrorDismiss: () -> Unit = {},
        onSaveConfirmationShow: () -> Unit = {},
    ) {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                SettingsScreen(
                    state = state,
                    onBack = onBack,
                    onApiKeyChange = onApiKeyChange,
                    onSave = onSave,
                    onSaveErrorDismiss = onSaveErrorDismiss,
                    onSaveConfirmationShow = onSaveConfirmationShow,
                )
            }
        }
    }

    // Loading

    @Test
    fun loading_state_displays_loading_page_and_hides_form() {
        setScreenContent(SettingsScreenState.Loading)

        composeTestRule.onNodeWithTag(AppScreenTestTags.TOP_BAR_TITLE).assertIsDisplayed()
        composeTestRule.onNodeWithTag(LoadingPageTestTags.CONTAINER).assertIsDisplayed()
        composeTestRule.onNodeWithTag(SettingsScreenTestTags.API_KEY_INPUT).assertDoesNotExist()
        composeTestRule.onNodeWithTag(SettingsScreenTestTags.SAVE_BUTTON).assertDoesNotExist()
    }

    // Original and Modified

    @Test
    fun settings_screen_renders_original_state_with_disabled_save_button() {
        setScreenContent(SettingsScreenState.Original(apiKey = API_KEY))

        composeTestRule.onNodeWithTag(AppScreenTestTags.TOP_BAR_TITLE).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.settings)).assertIsDisplayed()
        composeTestRule.onNodeWithTag(SettingsScreenTestTags.API_KEY_INPUT)
            .assertIsDisplayed()
            .assertIsEnabled()
        composeTestRule.onNodeWithTag(SettingsScreenTestTags.SAVE_BUTTON)
            .assertIsDisplayed()
            .assertIsNotEnabled()
    }

    @Test
    fun original_state_with_empty_api_key_does_not_display_validation_error() {
        setScreenContent(SettingsScreenState.Original(apiKey = ""))

        composeTestRule
            .onNodeWithText(context.getString(R.string.api_key_error_blank))
            .assertDoesNotExist()
    }

    @Test
    fun editing_api_key_triggers_onApiKeyChange() {
        var capturedApiKey = ""
        setScreenContent(
            state = SettingsScreenState.Original(apiKey = ""),
            onApiKeyChange = { capturedApiKey = it },
        )

        composeTestRule.onNodeWithTag(SettingsScreenTestTags.API_KEY_INPUT)
            .performTextInput("new-gemini-key")

        assertEquals("new-gemini-key", capturedApiKey)
    }

    @Test
    fun modified_state_with_valid_api_key_enables_save_button() {
        setScreenContent(SettingsScreenState.Modified(apiKey = "new-key"))

        composeTestRule.onNodeWithTag(SettingsScreenTestTags.SAVE_BUTTON).assertIsEnabled()
        composeTestRule
            .onNodeWithText(context.getString(R.string.api_key_error_blank))
            .assertDoesNotExist()
    }

    @Test
    fun modified_state_with_blank_api_key_displays_validation_error_and_disables_save_button() {
        setScreenContent(SettingsScreenState.Modified(apiKey = "   "))

        composeTestRule
            .onNodeWithText(context.getString(R.string.api_key_error_blank))
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(SettingsScreenTestTags.SAVE_BUTTON).assertIsNotEnabled()
    }

    @Test
    fun clicking_save_button_triggers_onSave_callback() {
        var saveClicked = false
        setScreenContent(
            state = SettingsScreenState.Modified(apiKey = "valid-key"),
            onSave = { saveClicked = true },
        )

        composeTestRule.onNodeWithTag(SettingsScreenTestTags.SAVE_BUTTON).performClick()

        assertTrue(saveClicked)
    }

    @Test
    fun clicking_back_button_triggers_onBack_callback() {
        var backClicked = false
        setScreenContent(
            state = SettingsScreenState.Original(apiKey = API_KEY),
            onBack = { backClicked = true },
        )

        composeTestRule.onNodeWithTag(AppScreenTestTags.BACK_BUTTON).performClick()

        assertTrue(backClicked)
    }

    // Saving

    @Test
    fun saving_state_disables_input_and_save_button() {
        setScreenContent(SettingsScreenState.Saving(apiKey = API_KEY))

        composeTestRule.onNodeWithTag(SettingsScreenTestTags.API_KEY_INPUT).assertIsNotEnabled()
        composeTestRule.onNodeWithTag(SettingsScreenTestTags.SAVE_BUTTON).assertIsNotEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.saving)).assertIsDisplayed()
    }

    // Save confirmation

    @Test
    fun original_state_with_save_confirmation_displays_snackbar_and_notifies_callback() {
        composeTestRule.mainClock.autoAdvance = false
        var confirmationShown = false
        setScreenContent(
            state = SettingsScreenState.Original(apiKey = API_KEY, showSaveConfirmation = true),
            onSaveConfirmationShow = { confirmationShown = true },
        )

        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule
            .onNodeWithText(context.getString(R.string.api_key_saved))
            .assertIsDisplayed()
        assertFalse(confirmationShown)

        composeTestRule.mainClock.advanceTimeBy(SNACKBAR_DISMISS_TIME_MS)

        assertTrue(confirmationShown)
        composeTestRule
            .onNodeWithText(context.getString(R.string.api_key_saved))
            .assertDoesNotExist()
    }

    @Test
    fun original_state_without_save_confirmation_does_not_display_snackbar() {
        setScreenContent(SettingsScreenState.Original(apiKey = API_KEY, showSaveConfirmation = false))

        composeTestRule
            .onNodeWithText(context.getString(R.string.api_key_saved))
            .assertDoesNotExist()
    }

    // Errors

    @Test
    fun load_error_state_displays_error_message_and_back_button_triggers_onBack() {
        var backClicked = false
        setScreenContent(
            state = SettingsScreenState.LoadError(error = IOException("Load failed")),
            onBack = { backClicked = true },
        )

        composeTestRule
            .onNodeWithText(context.getString(R.string.settings_load_error))
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(SettingsScreenTestTags.API_KEY_INPUT).assertDoesNotExist()

        composeTestRule.onNodeWithTag(SettingsScreenTestTags.LOAD_ERROR_BACK_BUTTON).performClick()

        assertTrue(backClicked)
    }

    @Test
    fun save_error_state_displays_dialog_and_dismiss_triggers_onSaveErrorDismiss() {
        var dismissed = false
        setScreenContent(
            state = SettingsScreenState.SaveError(
                error = IOException("Save failed"),
                apiKey = API_KEY,
            ),
            onSaveErrorDismiss = { dismissed = true },
        )

        composeTestRule.onNodeWithTag(SettingsScreenTestTags.SAVE_ERROR_DIALOG).assertIsDisplayed()
        composeTestRule
            .onNodeWithText(context.getString(R.string.settings_save_error))
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(SettingsScreenTestTags.API_KEY_INPUT).assertIsNotEnabled()
        composeTestRule.onNodeWithTag(SettingsScreenTestTags.SAVE_BUTTON).assertIsNotEnabled()

        composeTestRule
            .onNodeWithTag(SettingsScreenTestTags.SAVE_ERROR_DISMISS_BUTTON)
            .performClick()

        assertTrue(dismissed)
    }
}
