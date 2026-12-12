package pt.isel.pdm.ui.screens.chathistory

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryTestTags
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryUiState
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryView
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.core.Chat

@RunWith(AndroidJUnit4::class)
class ChatHistoryViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // TODO need review
    @Test
    fun chat_history_displays_empty_view_when_state_is_empty() {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryView(
                    state = ChatHistoryUiState.Empty,
                    onSelectChat = { _, _ -> },
                    onNewChat = {},
                    onBack = {},
                    onLoadNextPage = {},
                    onDeleteChat = {},
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.EMPTY).assertIsDisplayed()
    }

    // TODO need review
    @Test
    fun chat_history_displays_list_of_chats_when_state_is_show_chats() {
        val chat1 = Chat(id = 1, title = "First Chat")
        val chat2 = Chat(id = 2, title = "Second Chat")

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryView(
                    state = ChatHistoryUiState.ShowChats(chats = listOf(chat1, chat2)),
                    onSelectChat = { _, _ -> },
                    onNewChat = {},
                    onBack = {},
                    onLoadNextPage = {},
                    onDeleteChat = {},
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.LIST).assertIsDisplayed()
        composeTestRule.onNodeWithText("First Chat").assertIsDisplayed()
        composeTestRule.onNodeWithText("Second Chat").assertIsDisplayed()
    }

    // TODO need review
    @Test
    fun clicking_new_chat_button_triggers_on_new_chat_callback() {
        var newChatClicked = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryView(
                    state = ChatHistoryUiState.Empty,
                    onSelectChat = { _, _ -> },
                    onNewChat = { newChatClicked = true },
                    onBack = {},
                    onLoadNextPage = {},
                    onDeleteChat = {},
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.EMPTY).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(
            "New Chat",
            substring = true,
            ignoreCase = true
        ).performClick()

        assertTrue(newChatClicked)
    }

    // TODO need review
    @Test
    fun clicking_chat_item_triggers_on_select_chat_callback() {
        var selectedChatId: Int? = null
        val chat = Chat(id = 42, title = "Let's go")

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryView(
                    state = ChatHistoryUiState.ShowChats(chats = listOf(chat)),
                    onSelectChat = { id, _ -> selectedChatId = id },
                    onNewChat = {},
                    onBack = {},
                    onLoadNextPage = {},
                    onDeleteChat = {},
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Let's go").performClick()

        assertTrue(selectedChatId == 42)
    }
}
