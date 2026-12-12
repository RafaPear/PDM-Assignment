package pt.isel.pdm.ui.screens.chathistory

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.appScaffold.AppErrorDialogTestTags
import pt.isel.pdm.app.ui.appScaffold.AppScreenTestTags
import pt.isel.pdm.app.ui.appScaffold.ErrorAlertTestTags
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryTestTags
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryUiState
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryView
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryViewModel
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.core.Chat
import pt.isel.pdm.utils.fold

@RunWith(AndroidJUnit4::class)
class ChatHistoryViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun setViewContent(
        state: ChatHistoryUiState,
        onSelectChat: (chatId: Int, pageSize: Int) -> Unit = { _, _ -> },
        onNewChat: () -> Unit = {},
        onBack: () -> Unit = {},
        onLoadNextPage: () -> Unit = {},
        onDeleteChat: (chatId: Int) -> Unit = {},
        onRetry: () -> Unit = {},
    ) {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryView(
                    state = state,
                    onSelectChat = onSelectChat,
                    onNewChat = onNewChat,
                    onBack = onBack,
                    onLoadNextPage = onLoadNextPage,
                    onDeleteChat = onDeleteChat,
                    onRetry = onRetry,
                )
            }
        }
    }

    // Loading and Empty

    @Test
    fun chat_history_displays_skeleton_items_when_state_is_loading() {
        setViewContent(state = ChatHistoryUiState.Loading)

        composeTestRule.onNodeWithTag(AppScreenTestTags.TOP_BAR_TITLE).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.chat_history)).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ChatHistoryTestTags.LIST).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ChatHistoryTestTags.skeletonItem(0)).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ChatHistoryTestTags.EMPTY).assertDoesNotExist()
    }

    @Test
    fun chat_history_displays_empty_view_when_state_is_empty() {
        setViewContent(state = ChatHistoryUiState.Empty)

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.EMPTY).assertIsDisplayed()
        composeTestRule
            .onNodeWithText(context.getString(R.string.no_previous_conversations))
            .assertIsDisplayed()
    }

    // ShowChats and Pagination

    @Test
    fun chat_history_displays_list_of_chats_when_state_is_show_chats() {
        val chat1 = Chat(id = 1, title = "First Chat")
        val chat2 = Chat(id = 2, title = "Second Chat")

        setViewContent(state = ChatHistoryUiState.ShowChats(chats = listOf(chat1, chat2)))

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.LIST).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ChatHistoryTestTags.chatItem(1)).assertIsDisplayed()
        composeTestRule.onNodeWithText("First Chat").assertIsDisplayed()
        composeTestRule.onNodeWithTag(ChatHistoryTestTags.chatItem(2)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Second Chat").assertIsDisplayed()
    }

    @Test
    fun chat_history_displays_bottom_skeletons_when_loading_next_page() {
        val chats = (1..3).map { Chat(id = it, title = "Chat $it") }

        setViewContent(
            state = ChatHistoryUiState.ShowChats(
                chats = chats,
                isLoadingNextPage = true,
            ),
        )

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.chatItem(1)).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ChatHistoryTestTags.skeletonItem(0)).assertIsDisplayed()
    }

    @Test
    fun scrolling_to_bottom_triggers_on_load_next_page_callback() {
        val chats = (1..15).map { Chat(id = it, title = "Chat $it") }
        var loadNextPageCalls = 0

        setViewContent(
            state = ChatHistoryUiState.ShowChats(chats = chats),
            onLoadNextPage = { loadNextPageCalls++ },
        )

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.LIST)
            .performScrollToNode(hasTestTag(ChatHistoryTestTags.chatItem(15)))

        composeTestRule.waitForIdle()
        assertTrue(loadNextPageCalls >= 1)
    }

    // Actions

    @Test
    fun clicking_new_chat_button_triggers_on_new_chat_callback() {
        var newChatClicked = false
        setViewContent(
            state = ChatHistoryUiState.Empty,
            onNewChat = { newChatClicked = true },
        )

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.NEW_CHAT_FAB).performClick()

        assertTrue(newChatClicked)
    }

    @Test
    fun clicking_back_button_triggers_on_back_callback() {
        var backClicked = false
        setViewContent(
            state = ChatHistoryUiState.Empty,
            onBack = { backClicked = true },
        )

        composeTestRule.onNodeWithTag(AppScreenTestTags.BACK_BUTTON).performClick()

        assertTrue(backClicked)
    }

    @Test
    fun clicking_chat_item_triggers_on_select_chat_with_capped_page_size() {
        var selectedChatId: Int? = null
        var selectedPageSize: Int? = null
        val smallChat = Chat.restore(
            id = 42,
            title = "Small Chat",
            history = listOf("Hi", "Hello"),
        ).fold(onFailure = { error("Invalid chat") }, onSuccess = { it })
        val largeChat = Chat.restore(
            id = 99,
            title = "Large Chat",
            history = List(ChatHistoryViewModel.PAGE_SIZE + 4) { "Message $it" },
        ).fold(onFailure = { error("Invalid chat") }, onSuccess = { it })

        setViewContent(
            state = ChatHistoryUiState.ShowChats(chats = listOf(smallChat, largeChat)),
            onSelectChat = { id, pageSize ->
                selectedChatId = id
                selectedPageSize = pageSize
            },
        )

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.chatItem(42)).performClick()
        assertEquals(42, selectedChatId)
        assertEquals(2, selectedPageSize)

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.chatItem(99)).performClick()
        assertEquals(99, selectedChatId)
        assertEquals(ChatHistoryViewModel.PAGE_SIZE, selectedPageSize)
    }

    @Test
    fun clicking_delete_button_triggers_on_delete_chat_callback() {
        var deletedChatId: Int? = null
        val chat = Chat(id = 42, title = "Chat to delete")

        setViewContent(
            state = ChatHistoryUiState.ShowChats(chats = listOf(chat)),
            onDeleteChat = { deletedChatId = it },
        )

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.deleteChat(42)).performClick()

        assertEquals(42, deletedChatId)
    }

    // Error

    @Test
    fun chat_history_displays_error_dialog_and_confirming_triggers_on_retry() {
        var retryClicked = false
        setViewContent(
            state = ChatHistoryUiState.Error(
                message = "Failed to load history",
                severity = Severity.WARNING,
            ),
            onRetry = { retryClicked = true },
        )

        composeTestRule.onNodeWithTag(AppErrorDialogTestTags.WARNING_DIALOG).assertIsDisplayed()
        composeTestRule.onNodeWithText("Failed to load history").assertIsDisplayed()

        composeTestRule.onNodeWithTag(ErrorAlertTestTags.CONFIRM_BUTTON).performClick()

        assertTrue(retryClicked)
    }
}
