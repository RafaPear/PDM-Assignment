package pt.isel.pdm

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.app.adapters.fakes.FakeCredentialsRepository
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatUiState
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatViewModel
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message
import pt.isel.pdm.core.llm.LLMClient
import pt.isel.pdm.core.llm.LLMDomain
import pt.isel.pdm.core.llm.LLMModel
import pt.isel.pdm.core.llm.LLMProvider
import pt.isel.pdm.core.llm.LLMResult
import pt.isel.pdm.utils.success

@OptIn(ExperimentalCoroutinesApi::class)
class ActiveChatViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun new_empty_chat_is_not_saved_to_repository_when_initialized() = runTest {
        val repository = FakeChatRepository()

        val viewModel =
            createViewModel(repository)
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
            createViewModel(repository)
                .create(
                    ActiveChatViewModel::class.java,
                    androidx.lifecycle.viewmodel.CreationExtras.Empty
                )

        advanceUntilIdle()
        viewModel.onSendMessage("Hello Assistant")

        advanceUntilIdle()
        viewModel.collectDisplayedResponse()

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
            createViewModel(repository, initialChat.id)
                .create(
                    ActiveChatViewModel::class.java,
                    androidx.lifecycle.viewmodel.CreationExtras.Empty
                )

        advanceUntilIdle()
        viewModel.onSendMessage("Hello Assistant")
        advanceUntilIdle()
        viewModel.collectDisplayedResponse()
        advanceUntilIdle()
        viewModel.onSendMessage("Another message")
        advanceUntilIdle()
        viewModel.collectDisplayedResponse()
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
            createViewModel(repository, initialChat.id)
        )[ActiveChatViewModel::class.java]

        advanceUntilIdle()

        viewModel.onSendMessage("Hello Assistant")
        advanceUntilIdle()
        viewModel.collectDisplayedResponse()

        viewModel.onSendMessage("Another message")
        advanceUntilIdle()
        viewModel.collectDisplayedResponse()

        // Triggers onCleared() on the ViewModel
        viewModelStore.clear()
        advanceUntilIdle()

        val savedChat = repository.getChatById(2).getOrNull()
        assertEquals(2, savedChat?.id)
        assertEquals("Chat to be saved", savedChat?.title)
        assertEquals(4, savedChat?.size) // User message + Assistant response
    }

    @Test
    fun warning_error_is_dismissed_and_returns_to_idle() = runTest {
        val viewModel = ActiveChatViewModel.factory(
            activeChatId = null,
            chatRepository = FakeChatRepository(),
            credentialsRepository = FakeCredentialsRepository(),
        ).create(
            ActiveChatViewModel::class.java,
            androidx.lifecycle.viewmodel.CreationExtras.Empty,
        )

        advanceUntilIdle()
        assertTrue(viewModel.state.value is ActiveChatUiState.Error)

        viewModel.onDismissError()

        assertEquals(ActiveChatUiState.Idle, viewModel.state.value)
    }

    @Test
    fun selecting_provider_updates_and_persists_provider() = runTest {
        val credentialsRepository = FakeCredentialsRepository()
        val viewModel = ActiveChatViewModel.factory(
            activeChatId = null,
            chatRepository = FakeChatRepository(),
            credentialsRepository = credentialsRepository,
        ).create(
            ActiveChatViewModel::class.java,
            androidx.lifecycle.viewmodel.CreationExtras.Empty,
        )

        advanceUntilIdle()
        viewModel.onSelectProvider(LLMProvider.GEMINI)
        advanceUntilIdle()

        assertEquals(LLMProvider.GEMINI, viewModel.selectedProvider.value)
        assertEquals("GEMINI", credentialsRepository.getSelectedProvider())
        assertTrue(viewModel.availableModels.value.isEmpty())
    }

    private fun createViewModel(
        repository: FakeChatRepository,
        activeChatId: Int? = null,
    ) = ActiveChatViewModel.factory(
        activeChatId = activeChatId,
        chatRepository = repository,
        credentialsRepository = FakeCredentialsRepository(initialKey = "test-key"),
        clientFactory = { _, _ -> TestGeminiClient() },
    )

    private suspend fun ActiveChatViewModel.collectDisplayedResponse() {
        val displayingResponse = state.value as? ActiveChatUiState.DisplayingResponse ?: return
        displayingResponse.response.collect { }
    }
}

private class TestGeminiClient : LLMClient(LLMProvider.GEMINI) {
    override val restClient = HttpClient(CIO)

    override suspend fun handleGetModels(): LLMResult<Flow<LLMModel>> =
        success(flowOf(LLMModel(LLMProvider.GEMINI, "test-model")))

    override suspend fun handleSendMessage(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: Chat?,
    ): LLMResult<Message> = LLMDomain.buildAssistantMessage(prompt, "Test response")

    override fun handleSendMessageStreaming(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: Chat?,
    ): Flow<LLMResult<String>> = flowOf(success("Assistant response"))
}
