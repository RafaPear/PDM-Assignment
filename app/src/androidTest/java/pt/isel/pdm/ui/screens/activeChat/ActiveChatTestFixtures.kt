package pt.isel.pdm.ui.screens.activeChat

import androidx.lifecycle.viewmodel.CreationExtras
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flowOf
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.app.adapters.fakes.FakeCredentialsRepository
import pt.isel.pdm.app.ui.screens.activechat.viewModel.ActiveChatViewModel
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message
import pt.isel.pdm.core.llm.LLMClient
import pt.isel.pdm.core.llm.LLMDomain
import pt.isel.pdm.core.llm.LLMModel
import pt.isel.pdm.core.llm.LLMProvider
import pt.isel.pdm.core.llm.LLMResult
import pt.isel.pdm.core.repository.CredentialsRepository
import pt.isel.pdm.utils.onFailure
import pt.isel.pdm.utils.success

fun createTestChat(
    id: Int = 1,
    title: String = "Test chat",
    history: List<String> = listOf("Hello", "Hi there"),
): Chat = Chat.restore(id, title, history).onFailure { error("Invalid test chat history: $it") }

open class FakeLLMClient(
    private val modelNames: List<String> = listOf("test-model"),
    private val responseText: String = "Assistant response",
) : LLMClient(LLMProvider.GEMINI) {
    override val restClient = HttpClient(CIO)

    override suspend fun handleGetModels(): LLMResult<Flow<LLMModel>> =
        success(modelNames.map { LLMModel(LLMProvider.GEMINI, it) }.asFlow())

    override suspend fun handleSendMessage(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: Chat?,
    ): LLMResult<Message> = LLMDomain.buildAssistantMessage(prompt, responseText)

    override fun handleSendMessageStreaming(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: Chat?,
    ): Flow<LLMResult<String>> = flowOf(success(responseText))
}

fun createTestViewModel(
    repository: FakeChatRepository = FakeChatRepository(),
    activeChatId: Int? = null,
    credentialsRepository: CredentialsRepository? = FakeCredentialsRepository(initialKey = "test-key"),
    client: LLMClient = FakeLLMClient(),
): ActiveChatViewModel = ActiveChatViewModel.factory(
    activeChatId = activeChatId,
    chatRepository = repository,
    credentialsRepository = credentialsRepository,
    clientFactory = { _, _ -> client },
).create(
    ActiveChatViewModel::class.java,
    CreationExtras.Empty,
)
