package pt.isel.pdm.ui.screens.drawer

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.screens.drawer.AppDrawerContent
import pt.isel.pdm.app.ui.screens.drawer.AppDrawerTestTags
import pt.isel.pdm.app.ui.screens.drawer.DrawerModelSelection
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.llm.LLMModel
import pt.isel.pdm.core.llm.LLMProvider

@RunWith(AndroidJUnit4::class)
class AppDrawerContentTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setDrawerContent(
        chats: List<Chat> = emptyList(),
        activeChatId: Int? = null,
        onSelectChat: (Int) -> Unit = {},
        onNewChat: () -> Unit = {},
        onNavigateToChatHistory: () -> Unit = {},
        onNavigateToSettings: () -> Unit = {},
        onNavigateToAbout: () -> Unit = {},
        selectedProvider: LLMProvider = LLMProvider.GEMINI,
        onSelectProvider: (LLMProvider) -> Unit = {},
        availableModels: List<LLMModel> = emptyList(),
        isFetchingModels: Boolean = false,
        onSelectModel: (LLMModel) -> Unit = {},
        onRefreshModels: () -> Unit = {},
    ) {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                AppDrawerContent(
                    chats = chats,
                    activeChatId = activeChatId,
                    onSelectChat = onSelectChat,
                    onNewChat = onNewChat,
                    onNavigateToChatHistory = onNavigateToChatHistory,
                    onNavigateToSettings = onNavigateToSettings,
                    onNavigateToAbout = onNavigateToAbout,
                    modelSelection = DrawerModelSelection(
                        selectedProvider = selectedProvider,
                        onSelectProvider = onSelectProvider,
                        availableModels = availableModels,
                        isFetchingModels = isFetchingModels,
                        onSelectModel = onSelectModel,
                        onRefreshModels = onRefreshModels,
                    ),
                )
            }
        }
    }

    @Test
    fun app_drawer_renders_navigation_items() {
        setDrawerContent()

        composeTestRule.onNodeWithTag(AppDrawerTestTags.NEW_CHAT_BUTTON).assertIsDisplayed()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.RECENT_CHATS_LIST).assertExists()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.SETTINGS_ITEM).assertIsDisplayed()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.ABOUT_ITEM).assertIsDisplayed()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.CHAT_HISTORY_ITEM).assertIsDisplayed()
    }

    @Test
    fun clicking_new_chat_button_triggers_onNewChat() {
        var newChatClicked = false
        setDrawerContent(onNewChat = { newChatClicked = true })

        composeTestRule.onNodeWithTag(AppDrawerTestTags.NEW_CHAT_BUTTON).performClick()

        assertTrue(newChatClicked)
    }

    @Test
    fun clicking_settings_item_triggers_onNavigateToSettings() {
        var settingsOpened = false
        setDrawerContent(onNavigateToSettings = { settingsOpened = true })

        composeTestRule.onNodeWithTag(AppDrawerTestTags.SETTINGS_ITEM).performClick()

        assertTrue(settingsOpened)
    }

    @Test
    fun clicking_about_item_triggers_onNavigateToAbout() {
        var aboutOpened = false
        setDrawerContent(onNavigateToAbout = { aboutOpened = true })

        composeTestRule.onNodeWithTag(AppDrawerTestTags.ABOUT_ITEM).performClick()

        assertTrue(aboutOpened)
    }

    @Test
    fun clicking_chat_history_item_triggers_onNavigateToChatHistory() {
        var chatHistoryOpened = false
        setDrawerContent(onNavigateToChatHistory = { chatHistoryOpened = true })

        composeTestRule.onNodeWithTag(AppDrawerTestTags.CHAT_HISTORY_ITEM).performClick()

        assertTrue(chatHistoryOpened)
    }

    @Test
    fun app_drawer_displays_recent_chats_and_clicking_chat_triggers_onSelectChat() {
        val chats = listOf(
            Chat(id = 1, title = "Kotlin Coroutines"),
            Chat(id = 2, title = "Jetpack Compose"),
        )
        var selectedChatId: Int? = null
        setDrawerContent(
            chats = chats,
            activeChatId = 1,
            onSelectChat = { selectedChatId = it },
        )

        composeTestRule.onNodeWithTag(AppDrawerTestTags.RECENT_CHATS_LIST).assertIsDisplayed()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.recentChat(1)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Kotlin Coroutines").assertIsDisplayed()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.recentChat(2)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Jetpack Compose").assertIsDisplayed()

        composeTestRule.onNodeWithTag(AppDrawerTestTags.recentChat(2)).performClick()

        assertEquals(2, selectedChatId)
    }

//    @Test
//    fun provider_selector_lists_all_providers_and_marks_implementation_status() {
//        var selectedProvider: LLMProvider? = null
//        setDrawerContent(onSelectProvider = { selectedProvider = it })
//
//        composeTestRule.onNodeWithTag(AppDrawerTestTags.PROVIDER_SELECTOR).performClick()
//        composeTestRule.onNodeWithTag(
//            AppDrawerTestTags.providerOption(LLMProvider.GEMINI),
//        ).assertIsDisplayed()
//        composeTestRule.onNodeWithText("Not implemented yet").assertExists()
//        composeTestRule.onNodeWithTag(
//            AppDrawerTestTags.providerOption(LLMProvider.OPENAI),
//        ).performClick()
//
//        assertEquals(LLMProvider.OPENAI, selectedProvider)
//    }

    @Test
    fun model_selector_lists_available_models_and_selects_one() {
        val model = LLMModel(LLMProvider.GEMINI, "gemini-test", "Gemini Test")
        var selectedModel: LLMModel? = null
        setDrawerContent(
            availableModels = listOf(model),
            onSelectModel = { selectedModel = it },
        )

        composeTestRule.onNodeWithTag(AppDrawerTestTags.MODEL_SELECTOR).performClick()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.modelOption(model.name)).performClick()

        assertEquals(model, selectedModel)
    }

    @Test
    fun model_selector_displays_loading_animation_while_fetching() {
        setDrawerContent(isFetchingModels = true)

        composeTestRule.onNodeWithTag(AppDrawerTestTags.MODELS_LOADING).assertIsDisplayed()
        composeTestRule.onNodeWithTag(
            AppDrawerTestTags.MODELS_LOADING_INDICATOR,
        ).assertIsDisplayed()
        composeTestRule.onNodeWithText("Fetching models…").assertIsDisplayed()
    }

    @Test
    fun refresh_button_is_displayed_when_no_models_available_and_triggers_callback() {
        var refreshClicked = false
        setDrawerContent(
            availableModels = emptyList(),
            isFetchingModels = false,
            onRefreshModels = { refreshClicked = true },
        )

        composeTestRule.onNodeWithTag(AppDrawerTestTags.REFRESH_MODELS_BUTTON).assertIsDisplayed()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.REFRESH_MODELS_BUTTON).performClick()

        assertTrue(refreshClicked)
    }
}
