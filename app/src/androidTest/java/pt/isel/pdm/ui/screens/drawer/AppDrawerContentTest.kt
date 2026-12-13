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
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.core.Chat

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
}
