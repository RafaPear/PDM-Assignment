package pt.isel.pdm

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatViewModel
import pt.isel.pdm.core.Chat

@OptIn(ExperimentalCoroutinesApi::class)
class ActiveChatViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun new_empty_chat_is_not_saved_to_repository_when_initialized() = runTest {
        val repository = FakeChatRepository()

        val viewModel =
            ActiveChatViewModel.factory(activeChatId = null, chatRepository = repository)
                .create(
                    ActiveChatViewModel::class.java,
                    androidx.lifecycle.viewmodel.CreationExtras.Empty
                )

        advanceUntilIdle()

        assertEquals(0, viewModel.chat.size)
        val savedChat = repository.getChatById(0).getOrNull()
        assertNull("Empty chat should not be saved in repository", savedChat)
    }

    @Test
    fun sending_first_message_saves_chat_and_assistant_response_to_repository() = runTest {
        val repository = FakeChatRepository()

        val viewModel =
            ActiveChatViewModel.factory(activeChatId = null, chatRepository = repository)
                .create(
                    ActiveChatViewModel::class.java,
                    androidx.lifecycle.viewmodel.CreationExtras.Empty
                )

        advanceUntilIdle()
        viewModel.onSendMessage("Hello Assistant")

        advanceUntilIdle()

        val savedChat = repository.getChatById(0).getOrNull()
        assertEquals(0, savedChat?.id)
        assertEquals(2, savedChat?.size) // User message + Assistant response
    }

    @Test
    fun sending_subsequent_message_does_not_re_save_chat_to_repository() = runTest {
        val repository = FakeChatRepository()

        val initialChat = Chat(id = 1, title = "Existing Chat")
        repository.saveChat(initialChat)

        val viewModel =
            ActiveChatViewModel.factory(activeChatId = initialChat.id, chatRepository = repository)
                .create(
                    ActiveChatViewModel::class.java,
                    androidx.lifecycle.viewmodel.CreationExtras.Empty
                )

        advanceUntilIdle()
        viewModel.onSendMessage("Hello Assistant")
        advanceUntilIdle()
        viewModel.onRendered()
        advanceUntilIdle()
        viewModel.onSendMessage("Another message")
        advanceUntilIdle()
        viewModel.onRendered()
        advanceUntilIdle()

        val savedChat = repository.getChatById(1).getOrNull()
        assertEquals(2, savedChat?.size)
    }

    @Test
    fun clearing_view_model_saves_chat_history_to_repository() = runTest {
        val repository = FakeChatRepository()

        val initialChat = Chat(id = 2, title = "Chat to be saved")
        repository.saveChat(initialChat)

        val viewModelStore = ViewModelStore()
        val viewModel = ViewModelProvider(
            viewModelStore,
            ActiveChatViewModel.factory(activeChatId = initialChat.id, chatRepository = repository)
        )[ActiveChatViewModel::class.java]

        advanceUntilIdle()

        viewModel.onSendMessage("Hello Assistant")
        advanceUntilIdle()
        viewModel.onRendered()

        viewModel.onSendMessage("Another message")
        advanceUntilIdle()
        viewModel.onRendered()

        // Triggers onCleared() on the ViewModel
        viewModelStore.clear()
        advanceUntilIdle()

        val savedChat = repository.getChatById(2).getOrNull()
        assertEquals(2, savedChat?.id)
        assertEquals("Chat to be saved", savedChat?.title)
        assertEquals(4, savedChat?.size) // User message + Assistant response
    }
}
