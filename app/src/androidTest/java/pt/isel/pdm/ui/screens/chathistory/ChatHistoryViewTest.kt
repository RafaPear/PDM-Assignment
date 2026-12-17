package pt.isel.pdm.ui.screens.chatHistory

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.appScaffold.AppErrorDialogTestTags
import pt.isel.pdm.app.ui.appScaffold.ErrorAlertTestTags
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryTestTags
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryUiState
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryView
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

@RunWith(AndroidJUnit4::class)
class ChatHistoryViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun chat_history_view_displays_chat_titles_and_selects_chat_with_page_size() {
        val chats = listOf(
            createHistoryTestChat(id = 3, title = "Compose chat", history = listOf("Hi", "Hello")),
            createHistoryTestChat(id = 4, title = "Kotlin chat", history = listOf("Question")),
        )
        var selectedChatId = 0
        var selectedPageSize = 0

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryView(
                    state = ChatHistoryUiState.ShowChats(chats),
                    onSelectChat = { id, pageSize ->
                        selectedChatId = id
                        selectedPageSize = pageSize
                    },
                    onNewChat = {},
                    onBack = {},
                    onLoadNextPage = {},
                    onDeleteChat = {},
                    onRetry = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.LIST).assertIsDisplayed()
        composeTestRule.onNodeWithText("Compose chat").assertIsDisplayed().performClick()

        assertEquals(3, selectedChatId)
        assertEquals(2, selectedPageSize)
        composeTestRule.onNodeWithText("Kotlin chat").assertIsDisplayed()
    }

    @Test
    fun chat_history_view_displays_empty_state_and_calls_new_chat() {
        var newChatCalls = 0

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryView(
                    state = ChatHistoryUiState.Empty,
                    onSelectChat = { _, _ -> },
                    onNewChat = { newChatCalls++ },
                    onBack = {},
                    onLoadNextPage = {},
                    onDeleteChat = {},
                    onRetry = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.EMPTY).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(
            contextString(R.string.new_chat),
        ).performClick()

        assertEquals(1, newChatCalls)
    }

    @Test
    fun chat_history_view_displays_loading_list() {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryView(
                    state = ChatHistoryUiState.Loading,
                    onSelectChat = { _, _ -> },
                    onNewChat = {},
                    onBack = {},
                    onLoadNextPage = {},
                    onDeleteChat = {},
                    onRetry = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.LIST).assertIsDisplayed()
    }

    @Test
    fun chat_history_view_displays_error_dialog_and_retries_when_confirmed() {
        var retryCalls = 0
        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryView(
                    state = ChatHistoryUiState.Error(
                        message = "Could not load chat history",
                        severity = Severity.WARNING,
                    ),
                    onSelectChat = { _, _ -> },
                    onNewChat = {},
                    onBack = {},
                    onLoadNextPage = {},
                    onDeleteChat = {},
                    onRetry = { retryCalls++ },
                )
            }
        }

        composeTestRule.onNodeWithTag(AppErrorDialogTestTags.WARNING_DIALOG).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ErrorAlertTestTags.CONFIRM_BUTTON).performClick()
        assertEquals(1, retryCalls)
    }

    private fun contextString(resourceId: Int): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(resourceId)
}
