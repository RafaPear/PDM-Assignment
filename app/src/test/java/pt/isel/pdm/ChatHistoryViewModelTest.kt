package pt.isel.pdm

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryUiState
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryViewModel
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.repositorys.ChatRepository

@OptIn(ExperimentalCoroutinesApi::class)
class ChatHistoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun chat_history_state_is_empty_when_repository_has_no_chats() = runTest {
        val viewModel = createViewModel(FakeChatRepository())
        observe(viewModel)

        advanceUntilIdle()

        assertEquals(ChatHistoryUiState.Empty, viewModel.state.value)
    }

    @Test
    fun chat_history_state_displays_chats_from_repository() = runTest {
        val chats = listOf(Chat(1, "First chat"), Chat(2, "Second chat"))
        val viewModel = createViewModel(FakeChatRepository(initialChats = chats))
        observe(viewModel)

        advanceUntilIdle()

        assertEquals(ChatHistoryUiState.ShowChats(chats), viewModel.state.value)
    }

    @Test
    fun loading_next_page_preserves_existing_chats_then_appends_more() = runTest {
        val chats = (1..(ChatHistoryViewModel.PAGE_SIZE + 2)).map { Chat(it, "Chat $it") }
        val viewModel = createViewModel(FakeChatRepository(initialChats = chats))
        observe(viewModel)
        runCurrent()

        assertEquals(
            ChatHistoryUiState.ShowChats(chats.take(ChatHistoryViewModel.PAGE_SIZE)),
            viewModel.state.value,
        )

        viewModel.loadNextPage()
        runCurrent()

        assertEquals(
            ChatHistoryUiState.ShowChats(
                chats = chats.take(ChatHistoryViewModel.PAGE_SIZE),
                isLoadingNextPage = true,
            ),
            viewModel.state.value,
        )

        advanceTimeBy(10_000)
        runCurrent()

        assertEquals(ChatHistoryUiState.ShowChats(chats), viewModel.state.value)
    }

    @Test
    fun load_next_page_does_not_change_state_when_current_page_is_not_full() = runTest {
        val chats = listOf(Chat(1, "Only chat"))
        val viewModel = createViewModel(FakeChatRepository(initialChats = chats))
        observe(viewModel)
        advanceUntilIdle()

        viewModel.loadNextPage()
        advanceUntilIdle()

        assertEquals(ChatHistoryUiState.ShowChats(chats), viewModel.state.value)
    }

    @Test
    fun removing_chat_updates_history() = runTest {
        val chats = listOf(Chat(1, "First chat"), Chat(2, "Second chat"))
        val viewModel = createViewModel(FakeChatRepository(initialChats = chats))
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onRemoveChat(1)
        advanceUntilIdle()

        assertEquals(ChatHistoryUiState.ShowChats(listOf(chats.last())), viewModel.state.value)
    }

    @Test
    fun retry_reloads_history_after_repository_error() = runTest {
        val chats = listOf(Chat(1, "Recovered chat"))
        var shouldFail = true
        val repository = FlakyChatRepository(chats) { shouldFail }
        val viewModel = createViewModel(repository)
        observe(viewModel)
        advanceUntilIdle()

        assertEquals(
            ChatHistoryUiState.Error("Temporary repository failure"),
            viewModel.state.value,
        )

        shouldFail = false
        viewModel.onRetry()
        advanceUntilIdle()

        assertEquals(ChatHistoryUiState.ShowChats(chats), viewModel.state.value)
    }

    private fun createViewModel(repository: ChatRepository) =
        ChatHistoryViewModel(
            onChatSelected = { _, _ -> },
            chatRepository = repository,
        )

    private fun TestScope.observe(viewModel: ChatHistoryViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
    }

    private class FlakyChatRepository(
        private val chatsToReturn: List<Chat>,
        private val shouldFail: () -> Boolean,
    ) : ChatRepository by FakeChatRepository() {
        override val chats: Flow<List<Chat>> = flow {
            if (shouldFail()) error("Temporary repository failure")
            emit(chatsToReturn)
        }

        override fun getChatsPagedFlow(page: Int, pageSize: Int): Flow<List<Chat>> =
            chats.map { allChats -> allChats.take(pageSize) }
    }
}
