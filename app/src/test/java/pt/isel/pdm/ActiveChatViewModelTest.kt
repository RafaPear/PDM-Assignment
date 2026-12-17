package pt.isel.pdm

import androidx.lifecycle.viewmodel.CreationExtras
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.app.adapters.fakes.FakeCredentialsRepository
import pt.isel.pdm.app.adapters.fakes.FakeModelRepository
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.screens.activechat.viewModel.ActiveChatUiState
import pt.isel.pdm.app.ui.screens.activechat.viewModel.ActiveChatViewModel
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message
import pt.isel.pdm.core.llm.LLMClient
import pt.isel.pdm.core.llm.LLMDomain
import pt.isel.pdm.core.llm.LLMModel
import pt.isel.pdm.core.llm.LLMProvider
import pt.isel.pdm.core.llm.LLMResult
import pt.isel.pdm.core.repository.ModelRepository
import pt.isel.pdm.utils.Either
import pt.isel.pdm.utils.success

@OptIn(ExperimentalCoroutinesApi::class)
class ActiveChatViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun new_empty_chat_is_not_saved_to_repository_when_initialized() = runTest {
        val repository = FakeChatRepository()
        val viewModel = createViewModel(repository)

        advanceUntilIdle()

        assertEquals(0, viewModel.chat.size)
        val savedChat = repository.getChatById(0).getOrNull()
        assertNull("Empty chat should not be saved in repository", savedChat)
    }

    @Test
    fun sending_first_message_saves_chat_and_assistant_response_to_repository() = runTest {
        val repository = FakeChatRepository()
        val viewModel = createViewModel(repository)

        advanceUntilIdle()
        viewModel.onSendMessage("Hello Assistant")

        advanceUntilIdle()
        viewModel.collectDisplayedResponse()

        val savedChat = repository.getChatById(viewModel.chat.id).getOrNull()
        assertEquals(1, savedChat?.id)
        assertEquals("Test response", savedChat?.title) // gerado pelo LLM
        assertEquals(2, savedChat?.size) // User message + Assistant response
    }

    @Test
    fun sending_subsequent_message_saves_new_messages_to_repository() = runTest {
        val repository = FakeChatRepository()

        val initialChat = Chat(id = 1, title = "Existing Chat")
        repository.saveChat(initialChat)

        val viewModel = createViewModel(repository, activeChatId = initialChat.id)

        advanceUntilIdle()
        viewModel.onSendMessage("Hello Assistant")
        advanceUntilIdle()
        viewModel.collectDisplayedResponse()
        advanceUntilIdle()
        viewModel.onSendMessage("Another message")
        advanceUntilIdle()
        viewModel.collectDisplayedResponse()
        advanceUntilIdle()

        assertEquals(4, viewModel.chat.size)
        val savedChat = repository.getChatById(1).getOrNull()
        assertEquals(4, savedChat?.size)
    }

    @Test
    fun onCancel_returns_to_idle_and_keeps_previous_exchange() = runTest {
        val repository = FakeChatRepository()
        val viewModel = createViewModel(
            repository = repository,
            client = CancellableStreamingGeminiClient(),
        )

        advanceUntilIdle()
        viewModel.onSendMessage("first")
        advanceUntilIdle()
        viewModel.collectDisplayedResponse()
        advanceUntilIdle()
        assertEquals(2, viewModel.chat.size)

        viewModel.onSendMessage("second")
        runCurrent()
        assertTrue(viewModel.state.value is ActiveChatUiState.DisplayingResponse)

        viewModel.onCancel()
        advanceUntilIdle()

        assertEquals(ActiveChatUiState.Idle, viewModel.state.value)
        assertEquals(2, viewModel.chat.size)
        assertEquals(2, repository.getChatById(1).getOrNull()?.size)
    }

    @Test
    fun deleteMessage_removes_selected_message_and_later_messages_from_chat_and_repository() =
        runTest {
            val repository = FakeChatRepository()
            val initialChat = restoredChat(
                id = 1,
                history = listOf("first", "answer", "second", "answer two"),
            )
            repository.saveChat(initialChat)
            val viewModel = createViewModel(repository, activeChatId = initialChat.id)

            advanceUntilIdle()
            viewModel.deleteMessage(viewModel.chat.messages[2] as Message.MessageUser)
            advanceUntilIdle()

            val expectedChat = restoredChat(1, listOf("first", "answer"))
            assertEquals(expectedChat, viewModel.chat)
            assertEquals(expectedChat, repository.getChatById(1).getOrNull())
            assertEquals(ActiveChatUiState.Idle, viewModel.state.value)
        }

    @Test
    fun deleteMessage_cancels_pending_response_before_removing_the_message() = runTest {
        val repository = FakeChatRepository()
        val initialChat = restoredChat(1, listOf("first", "answer"))
        repository.saveChat(initialChat)
        val viewModel = createViewModel(
            repository = repository,
            activeChatId = initialChat.id,
            client = CancellableStreamingGeminiClient(),
        )

        advanceUntilIdle()
        viewModel.onSendMessage("first")
        runCurrent()
        viewModel.onSendMessage("pending")
        runCurrent()
        assertTrue(viewModel.state.value is ActiveChatUiState.DisplayingResponse)

        viewModel.deleteMessage(viewModel.chat.messages.first() as Message.MessageUser)
        advanceUntilIdle()

        assertEquals(0, viewModel.chat.size)
        assertEquals(null, repository.getChatById(1).getOrNull()?.size)
        assertEquals(ActiveChatUiState.Idle, viewModel.state.value)
    }

    @Test
    fun editMessage_removes_later_messages_and_sends_the_replacement() = runTest {
        val repository = FakeChatRepository()
        val initialChat = restoredChat(
            id = 1,
            history = listOf("first", "answer", "old question", "old answer"),
        )
        repository.saveChat(initialChat)
        val viewModel = createViewModel(repository, activeChatId = initialChat.id)

        advanceUntilIdle()
        viewModel.editMessage(viewModel.chat.messages[2] as Message.MessageUser, "new question")
        advanceUntilIdle()

        val expectedChat = restoredChat(
            1,
            listOf("first", "answer", "new question", "Assistant response"),
        )
        assertEquals(expectedChat, viewModel.chat)
        assertEquals(expectedChat, repository.getChatById(1).getOrNull())
    }

    @Test
    fun warning_error_is_dismissed_and_returns_to_idle() = runTest {
        val viewModel = createViewModel(credentialsRepository = FakeCredentialsRepository())

        advanceUntilIdle()
        assertTrue(viewModel.state.value is ActiveChatUiState.Error)

        viewModel.onDismissError()

        assertEquals(ActiveChatUiState.Idle, viewModel.state.value)
    }

    @Test
    fun without_api_key_no_fetch_is_made_and_a_warning_is_shown() = runTest {
        val client = CountingGeminiClient()
        val credentialsRepository = FakeCredentialsRepository()
        val viewModel = createViewModel(
            credentialsRepository = credentialsRepository,
            client = client,
        )

        advanceUntilIdle()

        val error = viewModel.state.value as ActiveChatUiState.Error
        assertEquals(Severity.WARNING, error.severity)
        assertEquals(0, client.getModelsCalls)
        assertNull(viewModel.activeModelContext.value.client)
    }

    @Test
    fun returning_with_an_api_key_fetches_models_when_none_are_saved() = runTest {
        val client = CountingGeminiClient()
        val credentialsRepository = FakeCredentialsRepository()
        val viewModel = createViewModel(
            credentialsRepository = credentialsRepository,
            client = client,
        )

        advanceUntilIdle()
        assertEquals(0, client.getModelsCalls)

        credentialsRepository.setApiKey("new-key")
        viewModel.onEnsureModelsLoaded()
        advanceUntilIdle()

        assertEquals(1, client.getModelsCalls)
        assertEquals(listOf("test-model"), viewModel.availableModels.value.map { it.name })
    }

    @Test
    fun selecting_provider_updates_and_persists_provider() = runTest {
        val credentialsRepository = FakeCredentialsRepository()
        val viewModel = createViewModel(credentialsRepository = credentialsRepository)

        advanceUntilIdle()
        viewModel.onSelectProvider(LLMProvider.GEMINI)
        advanceUntilIdle()

        assertEquals(LLMProvider.GEMINI, viewModel.activeModelContext.value.provider)
        assertEquals("GEMINI", credentialsRepository.getSelectedProvider())
        assertTrue(viewModel.availableModels.value.isEmpty())
    }

    @Test
    fun selecting_model_updates_context_and_persists_choice() = runTest {
        val credentialsRepository = FakeCredentialsRepository(initialKey = "test-key")
        val viewModel = createViewModel(
            credentialsRepository = credentialsRepository,
            client = TestGeminiClient(listOf("model-a", "model-b")),
        )

        advanceUntilIdle()
        assertEquals("model-a", viewModel.activeModelContext.value.model?.name)

        val modelB = viewModel.availableModels.value.first { it.name == "model-b" }
        viewModel.onSelectModel(modelB)
        advanceUntilIdle()

        assertEquals(modelB, viewModel.activeModelContext.value.model)
        assertEquals("model-b", credentialsRepository.getSelectedModel())
    }

    @Test
    fun onRefreshModels_forces_a_new_fetch_and_updates_available_models() = runTest {
        val client = CountingGeminiClient()
        val viewModel = createViewModel(client = client)

        advanceUntilIdle()
        assertEquals(1, client.getModelsCalls)

        viewModel.onRefreshModels()
        advanceUntilIdle()

        assertEquals(2, client.getModelsCalls)
        assertEquals(listOf("test-model"), viewModel.availableModels.value.map { it.name })
        assertEquals("test-model", viewModel.activeModelContext.value.model?.name)
    }

    @Test
    fun models_already_in_repository_are_reused_by_another_view_model_without_fetching() = runTest {
        val modelRepository = FakeModelRepository()

        val firstClient = CountingGeminiClient()
        createViewModel(modelRepository = modelRepository, client = firstClient)
        advanceUntilIdle()
        assertEquals(1, firstClient.getModelsCalls)

        val secondClient = CountingGeminiClient()
        val secondViewModel =
            createViewModel(modelRepository = modelRepository, client = secondClient)
        advanceUntilIdle()

        assertEquals(0, secondClient.getModelsCalls)
        assertEquals(1, secondViewModel.availableModels.value.size)
        assertEquals("test-model", secondViewModel.activeModelContext.value.model?.name)
    }

    @Test
    fun saved_model_is_selected_from_models_already_in_repository_without_fetching() = runTest {
        val modelRepository = FakeModelRepository()
        modelRepository.setModels(
            LLMProvider.GEMINI,
            listOf(
                LLMModel(LLMProvider.GEMINI, "other-model"),
                LLMModel(LLMProvider.GEMINI, "saved-gemini-model"),
            ),
        )
        val client = CountingGeminiClient()
        val viewModel = createViewModel(
            credentialsRepository = FakeCredentialsRepository(
                initialKey = "test-key",
                initialModel = "saved-gemini-model",
                initialProvider = "GEMINI",
            ),
            modelRepository = modelRepository,
            client = client,
        )

        advanceUntilIdle()

        assertEquals(0, client.getModelsCalls)
        assertEquals("saved-gemini-model", viewModel.activeModelContext.value.model?.name)
        assertEquals(2, viewModel.availableModels.value.size)
    }

    @Test
    fun saved_model_missing_from_fetched_models_falls_back_to_first_available() = runTest {
        val client = CountingGeminiClient()
        val viewModel = createViewModel(
            credentialsRepository = FakeCredentialsRepository(
                initialKey = "test-key",
                initialModel = "non-existent-model",
                initialProvider = "GEMINI",
            ),
            client = client,
        )

        advanceUntilIdle()

        assertEquals(1, client.getModelsCalls)
        assertEquals("test-model", viewModel.activeModelContext.value.model?.name)
    }

    @Test
    fun available_models_update_automatically_when_repository_changes() = runTest {
        val modelRepository = FakeModelRepository()
        val viewModel = createViewModel(modelRepository = modelRepository)

        advanceUntilIdle()
        assertEquals(listOf("test-model"), viewModel.availableModels.value.map { it.name })

        modelRepository.setModels(
            LLMProvider.GEMINI,
            listOf(LLMModel(LLMProvider.GEMINI, "new-model")),
        )
        advanceUntilIdle()

        assertEquals(listOf("new-model"), viewModel.availableModels.value.map { it.name })
        assertEquals("new-model", viewModel.activeModelContext.value.model?.name)
    }


    private fun createViewModel(
        repository: FakeChatRepository = FakeChatRepository(),
        activeChatId: Int? = null,
        credentialsRepository: FakeCredentialsRepository =
            FakeCredentialsRepository(initialKey = "test-key"),
        modelRepository: ModelRepository = FakeModelRepository(),
        client: LLMClient = TestGeminiClient(),
    ): ActiveChatViewModel =
        ActiveChatViewModel.factory(
            activeChatId = activeChatId,
            chatRepository = repository,
            credentialsRepository = credentialsRepository,
            modelRepository = modelRepository,
            clientFactory = { _, _ -> client },
        ).create(
            ActiveChatViewModel::class.java,
            CreationExtras.Empty,
        )

    private fun restoredChat(id: Int, history: List<String>): Chat =
        when (val result = Chat.restore(id, "Existing Chat", history)) {
            is Either.Success -> result.value
            is Either.Failure -> error("Invalid test chat: ${result.value}")
        }

    private suspend fun ActiveChatViewModel.collectDisplayedResponse() {
        if (state.value is ActiveChatUiState.DisplayingResponse) onAnimationComplete()
    }
}

private open class TestGeminiClient(
    private val modelNames: List<String> = listOf("test-model"),
) : LLMClient(LLMProvider.GEMINI) {
    override val restClient = HttpClient(CIO)

    override suspend fun handleGetModels(): LLMResult<Flow<LLMModel>> =
        success(modelNames.map { LLMModel(LLMProvider.GEMINI, it) }.asFlow())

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

private class CountingGeminiClient(
    modelNames: List<String> = listOf("test-model"),
) : TestGeminiClient(modelNames) {
    var getModelsCalls = 0
        private set

    override suspend fun handleGetModels(): LLMResult<Flow<LLMModel>> {
        getModelsCalls++
        return super.handleGetModels()
    }
}

private class CancellableStreamingGeminiClient : TestGeminiClient() {
    private var sendCount = 0

    override fun handleSendMessageStreaming(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: Chat?,
    ): Flow<LLMResult<String>> {
        sendCount++
        return if (sendCount == 1) {
            flowOf(success("Assistant response"))
        } else {
            flow {
                emit(success("Partial response"))
                awaitCancellation()
            }
        }
    }
}
