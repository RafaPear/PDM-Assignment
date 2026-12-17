package pt.isel.pdm.app.ui.screens.activechat.viewModel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pt.isel.pdm.app.adapters.fakes.FakeModelRepository
import pt.isel.pdm.app.ui.screens.BasicViewModel
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.screens.activechat.viewModel.models.ActiveModelContext
import pt.isel.pdm.app.ui.screens.activechat.viewModel.models.LLMClientFactory
import pt.isel.pdm.app.ui.screens.activechat.viewModel.models.ModelSelector
import pt.isel.pdm.app.ui.screens.activechat.viewModel.models.createProviderClient
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.ChatError
import pt.isel.pdm.core.Message.MessageUser
import pt.isel.pdm.core.llm.LLMClient
import pt.isel.pdm.core.llm.LLMError
import pt.isel.pdm.core.llm.LLMModel
import pt.isel.pdm.core.llm.LLMProvider
import pt.isel.pdm.core.repository.ChatRepository
import pt.isel.pdm.core.repository.CredentialsRepository
import pt.isel.pdm.core.repository.ModelRepository
import pt.isel.pdm.utils.onFailure
import pt.isel.pdm.utils.onSuccess

class ActiveChatViewModel private constructor(
    activeChatId: Int?,
    private val repository: ChatRepository,
    credentialsRepository: CredentialsRepository?,
    modelRepository: ModelRepository,
    clientFactory: LLMClientFactory,
) : BasicViewModel() {

    private val _state = MutableStateFlow<ActiveChatUiState>(
        if (activeChatId != null && activeChatId > 0) ActiveChatUiState.Loading(activeChatId)
        else ActiveChatUiState.Idle
    )
    val state: StateFlow<ActiveChatUiState> = _state.asStateFlow()

    var chat: Chat = Chat.emptyChat()
        private set

    private var responseJob: Job? = null

    private val modelSelector = ModelSelector(
        scope = viewModelScope,
        credentialsRepository = credentialsRepository,
        modelRepository = modelRepository,
        clientFactory = clientFactory,
        onError = ::showError,
    )
    val isFetchingModels: StateFlow<Boolean> = modelSelector.isFetching
    val availableModels: StateFlow<List<LLMModel>> = modelSelector.availableModels
    val activeModelContext: StateFlow<ActiveModelContext> = modelSelector.context

    init {
        modelSelector.loadInitial()
        if (activeChatId != null && activeChatId > 0) loadChat(activeChatId)
    }

    private fun loadChat(chatId: Int) {
        viewModelScope.launch {
            repository.getChatById(chatId).fold(
                onFailure = {
                    chat = Chat.emptyChat()
                    showError("Failed to load chat.", Severity.WARNING)
                },
                onSuccess = { loaded -> chat = loaded },
            )
            _state.update { if (it is ActiveChatUiState.Loading) ActiveChatUiState.Idle else it }
        }
    }


    fun onSelectModel(model: LLMModel) = modelSelector.selectModel(model)

    fun onSelectProvider(provider: LLMProvider) = modelSelector.selectProvider(provider)

    fun onRefreshModels() = modelSelector.refreshModels()

    fun onEnsureModelsLoaded() = modelSelector.ensureModelsLoaded()

    fun onSendMessage(messageText: String) {
        if (messageText.isBlank() || _state.value !is ActiveChatUiState.Idle) return

        val (model, client) = modelSelector.context.value.check() ?: run {
            showError("Loading models, wait for a moment.", Severity.INFO)
            return
        }

        if (model.provider !in LLMProvider.available) {
            showError("${model.provider.simpleName} is not implemented yet.", Severity.WARNING)
            return
        }

        val userMessage = MessageUser(content = messageText.trimEnd(), chatId = chat.id)

        _state.value = ActiveChatUiState.WaitingResponse(userMessage = userMessage)
        responseJob = viewModelScope.launch {
            if (chat.id == 0 && !createChatWithTitle(client, model, userMessage)) return@launch
            streamResponse(client, model, userMessage, chat)
        }
    }

    private suspend fun streamResponse(
        client: LLMClient,
        model: LLMModel,
        userMessage: MessageUser,
        previousChat: Chat,
    ) {
        val accumulator = ResponseAccumulator()

        client.sendMessageStreaming(model, userMessage, previousChat)
            .onEach { result ->
                accumulator.accept(result)
                _state.value = ActiveChatUiState.DisplayingResponse(
                    response = accumulator.text(),
                    userMessage = userMessage,
                    isDone = false,
                )
            }
            .onCompletion { cause ->
                if (cause !is CancellationException && _state.value !is ActiveChatUiState.Error) {
                    _state.value = ActiveChatUiState.DisplayingResponse(
                        response = accumulator.text(),
                        userMessage = userMessage,
                        isDone = true,
                    )
                }
                onStreamCompleted(cause, accumulator, userMessage, previousChat)
            }
            .collect {}
    }

    private suspend fun onStreamCompleted(
        cause: Throwable?,
        accumulator: ResponseAccumulator,
        userMessage: MessageUser,
        previousChat: Chat,
    ) {
        if (cause is CancellationException) return

        if (cause != null) {
            showError("Error while receiving response: ${cause.message}")
            modelSelector.refreshModels()
            return
        }

        accumulator.error?.let {
            showError(it.toErrorMessage())
            modelSelector.refreshModels()
            return
        }
        if (accumulator.isEmpty) {
            showError(LLMError.EmptyResponse.toErrorMessage())
            return
        }
        persistExchange(userMessage, accumulator.text(), previousChat)
    }

    private suspend fun createChatWithTitle(
        client: LLMClient,
        model: LLMModel,
        firstMessage: MessageUser,
    ): Boolean =
        repository.createChat(generateTitle(client, model, firstMessage)).fold(
            onSuccess = {
                chat = it
                true
            },
            onFailure = {
                showError("Failed to create chat: ${it.message}", Severity.WARNING)
                false
            },
        )

    /** Pede um título ao LLM; se falhar, usa o início da mensagem. */
    private suspend fun generateTitle(
        client: LLMClient,
        model: LLMModel,
        firstMessage: MessageUser,
    ): String {
        var title = ""
        try {
            val prompt = MessageUser(TITLE_PROMPT + firstMessage.content, firstMessage.chatId)
            client.sendMessage(model, prompt).onSuccess { title = it.content.toTitle() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Ignore, the title will be the first message
        }
        return title.ifEmpty { firstMessage.content.toTitle() }
    }

    private fun String.toTitle(): String =
        trim().lineSequence().first().trim('"', '*', '#', ' ', '.').take(MAX_TITLE_LENGTH)

    private suspend fun persistExchange(
        userMessage: MessageUser,
        responseText: String,
        previousChat: Chat,
    ) {
        try {
            val updatedChat = chat
                .appendUserMessage(userMessage.content)
                .onFailure {
                    showError("Failed to append user message: ${it.message}")
                    return
                }
                .appendAssistantMessage(responseText)
                .onFailure {
                    showError("Failed to append assistant message: ${it.message}")
                    return
                }

            chat = updatedChat

            if (previousChat.size == 0) {
                repository.saveChat(updatedChat).onFailure {
                    showError("Failed to save chat: ${it.message}", Severity.WARNING)
                }
            } else {
                // Guarda as DUAS mensagens novas (utilizador + assistente).
                val firstNewPosition = updatedChat.size - 2
                updatedChat.toList().takeLast(2).forEachIndexed { i, message ->
                    repository.saveMessage(
                        chatId = updatedChat.id,
                        position = firstNewPosition + i,
                        message = message,
                    ).onFailure {
                        showError("Failed to save message: ${it.message}", Severity.WARNING)
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            showError("Failed to save assistant response: ${e.message}")
        }
    }

    fun onAnimationComplete() {
        if (_state.value !is ActiveChatUiState.Error)
            _state.value = ActiveChatUiState.Idle
    }

    fun onCancel() {
        val current = _state.value
        if (current is ActiveChatUiState.WaitingResponse || current is ActiveChatUiState.DisplayingResponse) {
            responseJob?.cancel()
            responseJob = null
            _state.value = ActiveChatUiState.Idle
        }
    }

    fun deleteMessage(message: MessageUser) {
        viewModelScope.launch {
            cancelPendingResponse()
            if (_state.value is ActiveChatUiState.WaitingResponse ||
                _state.value is ActiveChatUiState.DisplayingResponse
            ) {
                _state.value = ActiveChatUiState.Idle
                return@launch
            }
            removeMessageCascade(message)
        }
    }

    fun editMessage(message: MessageUser, newContent: String) {
        if (newContent.isBlank()) return

        viewModelScope.launch {
            cancelPendingResponse()
            if (removeMessageCascade(message)) onSendMessage(newContent)
        }
    }

    private suspend fun cancelPendingResponse() {
        responseJob?.cancelAndJoin()
        responseJob = null
        _state.value = ActiveChatUiState.Idle
    }

    private suspend fun removeMessageCascade(message: MessageUser): Boolean {
        val position = chat.messages.indexOf(message)

        val updatedChat = chat.removeCascade(message).onFailure {
            if (it is ChatError.MessageNotFound) return true
            showError(it.message, Severity.WARNING)
            return false
        }

        if (updatedChat.messages.isEmpty()) {
            repository.removeChat(updatedChat.id)
            chat = Chat.emptyChat()
        } else {
            chat = updatedChat
        }

        if (chat.id > 0) {
            repository.removeMessagesCascade(chat.id, position).onFailure {
                showError("Failed to delete messages: ${it.message}", Severity.WARNING)
                return false
            }
        }

        _state.value = ActiveChatUiState.Idle
        return true
    }

    fun onDismissError() {
        _state.update { if (it is ActiveChatUiState.Error) ActiveChatUiState.Idle else it }
    }

    fun onCameraClick() {
        TODO("Implement camera click: transition to CameraCapture")
    }

    fun getChatPaged(pageSize: Int): Flow<List<Chat>> =
        repository.getChatsPagedFlow(page = 0, pageSize = pageSize)


    private fun showError(message: String, severity: Severity = Severity.CRITICAL) {
        _state.value = ActiveChatUiState.Error(message, severity)
    }

    companion object {
        private const val MAX_TITLE_LENGTH = 40
        private const val TITLE_PROMPT =
            "Generate a short title (at most 5 words) for a chat that starts with the message " +
                    "below. Use the language of the message. Reply with the title only.\n\n"

        fun factory(
            activeChatId: Int?,
            chatRepository: ChatRepository,
            credentialsRepository: CredentialsRepository? = null,
            modelRepository: ModelRepository = FakeModelRepository(),
            clientFactory: LLMClientFactory = ::createProviderClient,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ActiveChatViewModel(
                    activeChatId = activeChatId,
                    repository = chatRepository,
                    credentialsRepository = credentialsRepository,
                    modelRepository = modelRepository,
                    clientFactory = clientFactory,
                )
            }
        }
    }
}
