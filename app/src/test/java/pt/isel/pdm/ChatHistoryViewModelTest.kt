package pt.isel.pdm

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryUiState
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryViewModel
import pt.isel.pdm.core.Chat

@OptIn(ExperimentalCoroutinesApi::class)
class ChatHistoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // TODO need review
    @Test
    fun initial_state_starts_in_loading_and_emits_show_chats_when_chats_exist() = runTest {
        val chat1 = Chat(id = 1, title = "Chat 1")
        val chat2 = Chat(id = 2, title = "Chat 2")
        val repository = FakeChatRepository(initialChats = listOf(chat1, chat2))

        val viewModel = ChatHistoryViewModel(
            onChatSelected = { _, _ -> },
            chatRepository = repository
        )

        backgroundScope.launch { viewModel.state.collect {} }
        advanceUntilIdle()

        val currentState = viewModel.state.value
        assertTrue(
            "State should be ShowChats when repository contains chats",
            currentState is ChatHistoryUiState.ShowChats
        )
        assertEquals(2, (currentState as ChatHistoryUiState.ShowChats).chats.size)
    }

    // TODO need review
    @Test
    fun initial_state_emits_empty_state_when_repository_has_no_chats() = runTest {
        val repository = FakeChatRepository(initialChats = emptyList())

        val viewModel = ChatHistoryViewModel(
            onChatSelected = { _, _ -> },
            chatRepository = repository
        )

        backgroundScope.launch { viewModel.state.collect {} }
        advanceUntilIdle()

        assertEquals(ChatHistoryUiState.Empty, viewModel.state.value)
    }

    // TODO need review
    @Test
    fun on_remove_chat_removes_chat_from_repository_and_updates_ui_state() = runTest {
        val chat = Chat(id = 1, title = "Chat to remove")
        val repository = FakeChatRepository(initialChats = listOf(chat))

        val viewModel = ChatHistoryViewModel(
            onChatSelected = { _, _ -> },
            chatRepository = repository
        )

        backgroundScope.launch { viewModel.state.collect {} }
        advanceUntilIdle()
        assertTrue(viewModel.state.value is ChatHistoryUiState.ShowChats)

        viewModel.onRemoveChat(1)
        advanceUntilIdle()

        assertEquals(ChatHistoryUiState.Empty, viewModel.state.value)
    }

    // TODO need review
    @Test
    fun on_new_chat_triggers_on_chat_selected_callback_with_null_id() = runTest {
        var selectedId: Int? = -1
        var selectedPageSize: Int = -1

        val repository = FakeChatRepository()
        val viewModel = ChatHistoryViewModel(
            onChatSelected = { id, size ->
                selectedId = id
                selectedPageSize = size
            },
            chatRepository = repository
        )

        backgroundScope.launch { viewModel.state.collect {} }
        advanceUntilIdle()
        viewModel.onNewChat()

        assertEquals(null, selectedId)
        assertEquals(0, selectedPageSize)
    }

    // TODO need review
    @Test
    fun load_next_page_does_not_increment_page_when_chats_count_is_less_than_limit() = runTest {
        val chats = (1..5).map { Chat(id = it, title = "Chat $it") }
        val repository = FakeChatRepository(initialChats = chats)

        val viewModel = ChatHistoryViewModel(
            onChatSelected = { _, _ -> },
            chatRepository = repository
        )

        backgroundScope.launch { viewModel.state.collect {} }
        advanceUntilIdle()

        // Page limit for page 0 is PAGE_SIZE (10). We only have 5 items (< 10).
        viewModel.loadNextPage()
        advanceUntilIdle()

        val currentState = viewModel.state.value as ChatHistoryUiState.ShowChats
        assertEquals(5, currentState.chats.size)
    }
}
