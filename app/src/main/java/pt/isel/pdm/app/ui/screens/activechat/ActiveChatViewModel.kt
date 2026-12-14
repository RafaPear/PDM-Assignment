package pt.isel.pdm.app.ui.screens.activechat

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.BasicViewModel
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message.MessageUser
import pt.isel.pdm.core.llm.LLMClient
import pt.isel.pdm.core.llm.LLMError
import pt.isel.pdm.core.llm.LLMModel
import pt.isel.pdm.core.llm.LLMProvider
import pt.isel.pdm.core.llm.LLMResult
import pt.isel.pdm.core.repository.ChatRepository
import pt.isel.pdm.core.repository.CredentialsRepository
import pt.isel.pdm.llm.GeminiLLMClient
import pt.isel.pdm.utils.Either
import pt.isel.pdm.utils.onFailure

sealed interface ActiveChatUiState {
    data class Loading(
        val chatId: Int?,
    ) : ActiveChatUiState

    data object Idle : ActiveChatUiState

    data class WaitingResponse(
        val messageSent: MessageUser,
    ) : ActiveChatUiState

    data class DisplayingResponse(
        val response: Flow<LLMResult<String>>,
    ) : ActiveChatUiState

    data class Error(
        override val message: String,
        override val severity: Severity = Severity.CRITICAL,
    ) : ActiveChatUiState, AppError
}

@Suppress("TooManyFunctions") // TODO
class ActiveChatViewModel private constructor(
    activeChatId: Int?,
    private val repository: ChatRepository,
    private val credentialsRepository: CredentialsRepository? = null,
    private val clientFactory: (LLMProvider, String) -> LLMClient = ::createProviderClient,
) : BasicViewModel() {

    private var activeLlmClient: LLMClient? = null
    private var sendMessageJob: Job? = null

    private val _availableModels = MutableStateFlow<List<LLMModel>>(emptyList())
    val availableModels: StateFlow<List<LLMModel>> = _availableModels.asStateFlow()

    private val _isFetchingModels = MutableStateFlow(false)
    val isFetchingModels: StateFlow<Boolean> = _isFetchingModels.asStateFlow()

    private val _selectedProvider = MutableStateFlow(LLMProvider.GEMINI)
    val selectedProvider: StateFlow<LLMProvider> = _selectedProvider.asStateFlow()

    private val _selectedModel = MutableStateFlow<LLMModel>(LLMModel.emptyModel)
    val selectedModel: StateFlow<LLMModel> = _selectedModel.asStateFlow()

    private val _state = MutableStateFlow(
        if (activeChatId != null && activeChatId > 0) ActiveChatUiState.Loading(activeChatId)
        else ActiveChatUiState.Idle
    )
    val state: StateFlow<ActiveChatUiState> = _state.asStateFlow()

    var chat: Chat = Chat.emptyChat()
        private set

    init {
        viewModelScope.launch {
            loadCredentialsAndModels()
        }

        if (activeChatId != null && activeChatId > 0) {
            viewModelScope.launch {
                repository.getChatById(activeChatId).fold(
                    onFailure = {
                        chat = Chat.emptyChat()
                        _state.value = ActiveChatUiState.Idle
                    },
                    onSuccess = { loadedChat ->
                        chat = loadedChat
                        _state.value = ActiveChatUiState.Idle
                    }
                )
            }
        } else {
            chat = Chat.emptyChat()
            _state.value = ActiveChatUiState.Idle
        }
    }

    @Suppress("TooGenericExceptionCaught") // TODO
    private suspend fun loadCredentialsAndModels() {
        val savedProviderName = try {
            credentialsRepository?.getSelectedProvider()
        } catch (e: Exception) {
            _state.value = ActiveChatUiState.Error(
                message = "Error occurred while fetching selected provider: ${e.message}",
                severity = Severity.WARNING
            )
            return
        }

        val provider = LLMProvider.entries
            .firstOrNull { it != LLMProvider.EMPTY && it.name == savedProviderName }
            ?: LLMProvider.GEMINI
        _selectedProvider.value = provider
        loadModelsForProvider(provider)
    }

    @Suppress("ReturnCount", "TooGenericExceptionCaught") // TODO
    private suspend fun loadModelsForProvider(provider: LLMProvider) {
        _availableModels.value = emptyList()
        _selectedModel.value = LLMModel.emptyModel
        activeLlmClient = null

        if (provider != LLMProvider.GEMINI) {
            _isFetchingModels.value = false
            return
        }

        _isFetchingModels.value = true
        try {
            val apiKey = getApiKey()
            if (apiKey.isNullOrBlank()) {
                _state.value = ActiveChatUiState.Error(
                    message = "No API key available.",
                    severity = Severity.WARNING,
                )
                return
            }

            val savedModelName = try {
                credentialsRepository?.getSelectedModel()
            } catch (e: Exception) {
                _state.value = ActiveChatUiState.Error(
                    message = "Error occurred while fetching selected model: ${e.message}",
                    severity = Severity.WARNING
                )
                return
            }

            val client = clientFactory(provider, apiKey)
            when (val result = client.getModels()) {
                is Either.Success -> {
                    if (_selectedProvider.value != provider) return
                    activeLlmClient = client
                    val fetchedModels = result.value
                    _availableModels.value = fetchedModels
                    val savedModel = fetchedModels.firstOrNull { it.name == savedModelName }
                    _selectedModel.value =
                        savedModel ?: fetchedModels.firstOrNull() ?: LLMModel.emptyModel
                }

                is Either.Failure -> {
                    if (_selectedProvider.value != provider) return
                    _state.value = ActiveChatUiState.Error(
                        message = "Error occurred while fetching models: ${result.value}",
                        severity = Severity.WARNING
                    )
                }
            }
        } finally {
            if (_selectedProvider.value == provider) {
                _isFetchingModels.value = false
            }
        }
    }

    @Suppress("TooGenericExceptionCaught")// TODO
    fun onSelectModel(model: LLMModel) {
        if (model.provider != _selectedProvider.value) return
        _selectedModel.value = model
        viewModelScope.launch {
            try {
                credentialsRepository?.setSelectedModel(model.name)
            } catch (e: Exception) {
                _state.value = ActiveChatUiState.Error(
                    message = "Error occurred while saving selected model: ${e.message}",
                    severity = Severity.WARNING
                )
            }
        }
    }

    @Suppress("TooGenericExceptionCaught")// TODO
    fun onSelectProvider(provider: LLMProvider) {
        if (provider == LLMProvider.EMPTY || provider == _selectedProvider.value) return

        _selectedProvider.value = provider
        _availableModels.value = emptyList()
        _selectedModel.value = LLMModel.emptyModel
        activeLlmClient = null
        _isFetchingModels.value = provider == LLMProvider.GEMINI

        viewModelScope.launch {
            try {
                credentialsRepository?.setSelectedProvider(provider.name)
            } catch (e: Exception) {
                _state.value = ActiveChatUiState.Error(
                    message = "Error occurred while saving selected provider: ${e.message}",
                    severity = Severity.WARNING
                )
            }
            loadModelsForProvider(provider)
        }
    }

    fun onDismissError() {
        if (_state.value is ActiveChatUiState.Error) {
            _state.value = ActiveChatUiState.Idle
        }
    }

    fun onScreenResumed() {
        viewModelScope.launch {
            loadCredentialsAndModels()
        }
    }

    override fun onCleared() {
        super.onCleared()
        CoroutineScope(Dispatchers.Main.immediate + NonCancellable).launch {
            if (chat.size > 0) {
                repository.saveChat(chat)
            }
        }
    }

    // TODO
    @Suppress("LongMethod", "CyclomaticComplexMethod", "TooGenericExceptionCaught")
    private fun sendMessage(
        userMessage: MessageUser,
        previousChat: Chat,
    ) {
        sendMessageJob = viewModelScope.launch {
            try {
                val provider = _selectedProvider.value
                if (provider != LLMProvider.GEMINI) {
                    _state.value = ActiveChatUiState.Error(
                        message = "${provider.simpleName} is not implemented yet.",
                        severity = Severity.WARNING,
                    )
                    return@launch
                }

                if (activeLlmClient == null && credentialsRepository != null) {
                    val apiKey = getApiKey()

                    if (apiKey.isNullOrBlank()) {
                        _state.value = ActiveChatUiState.Error(
                            message = "No API key available.",
                            severity = Severity.WARNING,
                        )
                        return@launch
                    }
                    activeLlmClient = clientFactory(provider, apiKey)
                }

                val client = activeLlmClient

                if (client == null) {
                    _state.value =
                        ActiveChatUiState.Error(
                            message = "No LLM client available.",
                            severity = Severity.CRITICAL
                        )
                    return@launch
                }


                val modelToUse = _selectedModel.value
                if (modelToUse == LLMModel.emptyModel) {
                    _state.value = ActiveChatUiState.Error(
                        message = "No model selected.",
                        severity = Severity.WARNING,
                    )
                    return@launch
                }

                val responseText = StringBuilder()
                var streamingError: LLMError? = null

                val responseFlow = client.sendMessageStreaming(
                    modelToUse,
                    userMessage,
                    previousChat,
                ).onEach { result ->
                    when (result) {
                        is Either.Success -> {
                            responseText.append(result.value)
                        }

                        is Either.Failure -> {
                            streamingError = result.value
                        }
                    }
                }
                    .onCompletion { cause ->
                        if (cause != null) {
                            _state.value = ActiveChatUiState.Error(
                                message = "Error while receiving response: ${cause.message}",
                            )
                            return@onCompletion
                        }

                        val error = streamingError

                        if (error != null) {
                            _state.value = ActiveChatUiState.Error(
                                message = error.toErrorMessage(),
                            )
                            return@onCompletion
                        }

                        if (responseText.isEmpty()) {
                            _state.value = ActiveChatUiState.Error(
                                message = LLMError.EmptyResponse.toErrorMessage(),
                            )
                            return@onCompletion
                        }

                        try {
                            val updatedChat = chat.appendAssistantMessage(
                                responseText.toString(),
                            ).onFailure {
                                _state.value = ActiveChatUiState.Error(
                                    message = "Failed to append assistant message: ${it.message}",
                                )
                                return@onCompletion
                            }

                            chat = updatedChat

                            if (previousChat.size == 0) {
                                repository.saveChat(updatedChat)
                                    .getOrElse { throw it }
                            } else {
                                val assistantMessage = updatedChat.last()

                                repository.saveMessage(
                                    chatId = updatedChat.id,
                                    position = updatedChat.size - 1,
                                    message = assistantMessage,
                                ).getOrElse { throw it }
                            }

                            _state.value = ActiveChatUiState.Idle

                        } catch (e: Exception) {
                            _state.value = ActiveChatUiState.Error(
                                message = "Failed to save assistant response: ${e.message}",
                            )
                        }
                    }

                _state.value = ActiveChatUiState.DisplayingResponse(
                    response = responseFlow,
                )

            } catch (e: Exception) {
                _state.value = ActiveChatUiState.Error(
                    message = "Failed to send message: ${e.message}",
                )
            }
        }
    }


    @Suppress("ReturnCount")// TODO
    fun onSendMessage(messageText: String) {
        if (messageText.isBlank()) return

        val provider = _selectedProvider.value
        if (provider != LLMProvider.GEMINI) {
            _state.value = ActiveChatUiState.Error(
                message = "${provider.simpleName} is not implemented yet.",
                severity = Severity.WARNING,
            )
            return
        }

        val currentState = _state.value

        if (currentState is ActiveChatUiState.Idle) {
            val previousChat = chat
            val newChat = chat.appendUserMessage(messageText.trimEnd()).onFailure {
                _state.value = ActiveChatUiState.Error(
                    message = "Failed to append message: ${it.message}",
                    severity = Severity.CRITICAL,
                )
                return
            }

            val userMessage = newChat.last { it is MessageUser } as MessageUser

            chat = newChat
            _state.value = ActiveChatUiState.WaitingResponse(
                messageSent = userMessage,
            )

            sendMessage(userMessage, previousChat)
        }
    }

    fun onCancel() {
        sendMessageJob?.cancel()
        sendMessageJob = null

        val currentState = _state.value
        if (currentState is ActiveChatUiState.WaitingResponse
            || currentState is ActiveChatUiState.DisplayingResponse
        ) {
            val lastUserMessage = chat.lastOrNull { it is MessageUser }

            val newChat = if (lastUserMessage != null) {
                chat.removeCascade(lastUserMessage).onFailure {
                    _state.value =
                        ActiveChatUiState.Error("Failed to remove message: ${it.message}")
                    chat
                }
            } else {
                chat
            }

            chat = newChat
            _state.value = ActiveChatUiState.Idle
        }
    }

    fun onCameraClick() {
        TODO("Implement camera click: transition to CameraCapture")
    }

    fun onRendered() {
        val currentState = _state.value
        if (currentState is ActiveChatUiState.DisplayingResponse) {
            _state.value = ActiveChatUiState.Idle
        }
    }

    @Suppress("TooGenericExceptionCaught")// TODO
    private suspend fun getApiKey(): String? {
        return try {
            credentialsRepository?.getApiKey()
        } catch (e: Exception) {
            _state.value = ActiveChatUiState.Error(
                message = "Failed to get API key: ${e.message}",
                severity = Severity.CRITICAL,
            )
            null
        }
    }

    fun getChatPaged(pageSize: Int): Flow<List<Chat>> =
        repository.getChatsPagedFlow(page = 0, pageSize = pageSize)

    companion object {
        fun factory(
            activeChatId: Int?,
            chatRepository: ChatRepository,
            credentialsRepository: CredentialsRepository? = null,
            clientFactory: (LLMProvider, String) -> LLMClient = ::createProviderClient,
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    ActiveChatViewModel(
                        activeChatId = activeChatId,
                        repository = chatRepository,
                        credentialsRepository = credentialsRepository,
                        clientFactory = clientFactory,
                    )
                }
            }
    }
}

private fun createProviderClient(provider: LLMProvider, apiKey: String): LLMClient =
    when (provider) {
        LLMProvider.GEMINI -> GeminiLLMClient(apiKey)
        LLMProvider.OPENAI, LLMProvider.GROQ, LLMProvider.EMPTY ->
            error("No client is implemented for $provider")
    }

private fun LLMError.toErrorMessage(): String = when (this) {
    LLMError.InvalidModel -> "Selected model is invalid."
    LLMError.InvalidProvider -> "Invalid LLM provider."
    LLMError.InvalidInput -> "Invalid input message."
    LLMError.ProviderUnavailable -> "LLM provider is currently unavailable."
    is LLMError.ProviderOverloaded -> "LLM provider overloaded: $message"
    is LLMError.ProviderRejected -> "LLM provider error (status $status)."
    LLMError.EmptyResponse -> "LLM provider returned empty response."
}
