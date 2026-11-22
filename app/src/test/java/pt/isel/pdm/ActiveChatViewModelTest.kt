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
    fun `new empty chat is not saved to repository when initialized`() = runTest {
        val repository = FakeChatRepository()
        val emptyChat = Chat(id = 0, title = "New Chat")

        val viewModel =
            ActiveChatViewModel.factory(activeChat = emptyChat, chatRepository = repository)
                .create(
                    ActiveChatViewModel::class.java,
                    androidx.lifecycle.viewmodel.CreationExtras.Empty
                )

        advanceUntilIdle()

        assertEquals(0, viewModel.state.value.chat.size)
        val savedChat = repository.getChatById(0).getOrNull()
        assertNull("Empty chat should not be saved in repository", savedChat)
    }

    @Test
    fun `sending a first message should save the chat to repository`() = runTest {
        val repository = FakeChatRepository()
        val emptyChat = Chat(id = 0, title = "New Chat")

        val viewModel =
            ActiveChatViewModel.factory(activeChat = emptyChat, chatRepository = repository)
                .create(
                    ActiveChatViewModel::class.java,
                    androidx.lifecycle.viewmodel.CreationExtras.Empty
                )

        viewModel.onSendMessage("Hello Assistant")

        advanceUntilIdle()

        val savedChat = repository.getChatById(0).getOrNull()
        assertEquals(0, savedChat?.id)
        assertEquals(2, savedChat?.size) // User message + Assistant response
    }

    @Test
    fun `should not save in repository if the message sending is not the first`() = runTest {
        val repository = FakeChatRepository()

        val initialChat = Chat(id = 1, title = "Existing Chat")
        val viewModel =
            ActiveChatViewModel.factory(activeChat = initialChat, chatRepository = repository)
                .create(
                    ActiveChatViewModel::class.java,
                    androidx.lifecycle.viewmodel.CreationExtras.Empty
                )

        viewModel.onSendMessage("Hello Assistant")
        advanceUntilIdle()
        viewModel.onRendered()
        advanceUntilIdle()
        viewModel.onSendMessage("Another message")
        advanceUntilIdle()
        viewModel.onRendered()
        advanceUntilIdle()

        val savedChat = repository.getChatById(1).getOrNull()
        // should only have 2 messages in the chat (first message sent and the response)
        assertEquals(2, savedChat?.size)
    }

    @Test
    fun `should save the chat when the viewModel is cleared`() = runTest {
        val repository = FakeChatRepository()

        val initialChat = Chat(id = 2, title = "Chat to be saved")

        val viewModelStore = ViewModelStore()
        val viewModel = ViewModelProvider(
            viewModelStore,
            ActiveChatViewModel.factory(activeChat = initialChat, chatRepository = repository)
        )[ActiveChatViewModel::class.java]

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
