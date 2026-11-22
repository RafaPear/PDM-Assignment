package pt.isel.pdm.app.ui.screens.activechat

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.BasicViewModel
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message.MessageUser
import pt.isel.pdm.core.fold
import pt.isel.pdm.core.repositorys.ChatRepository

sealed interface ActiveChatUiState {
    data class Loading(
        val chatId: Int?,
    ) : ActiveChatUiState

    data object Idle : ActiveChatUiState

    data class WaitingResponse(
        val messageSent: MessageUser
    ) : ActiveChatUiState

    data class DisplayingResponse(
        val response: String,
    ) : ActiveChatUiState

    data class DisplayError(
        override val message: String,
        override val severity: Severity = Severity.CRITICAL,
    ) : ActiveChatUiState, AppError
}

class ActiveChatViewModel private constructor(
    activeChatId: Int?,
    private val repository: ChatRepository,
) : BasicViewModel() {
    private val _state = MutableStateFlow<ActiveChatUiState>(
        if (activeChatId != null && activeChatId > 0) ActiveChatUiState.Loading(activeChatId)
        else ActiveChatUiState.Idle
    )
    val state: StateFlow<ActiveChatUiState> = _state.asStateFlow()

    private val _response = MutableStateFlow<String?>(null)
    val response: StateFlow<String?> = _response.asStateFlow()

    var chat: Chat = Chat.emptyChat()
        private set

    init {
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

    override fun onCleared() {
        super.onCleared()
        CoroutineScope(Dispatchers.Main.immediate + NonCancellable).launch {
            if (chat.size > 0) {
                repository.saveChat(chat)
            }
        }
    }

    private fun sendMessage() = viewModelScope.launch {
        // TODO: In the future, sending the message to the service will return the AI-generated title
        val responseText = "Response TODO" // TODO send message

        val newChat = chat.appendAssistantMessage(responseText).fold(
            onFailure = {
                _state.value = ActiveChatUiState.DisplayError(
                    message = "Failed to append message: ${it.message}",
                    severity = Severity.CRITICAL,
                )
                return@launch
            },
            onSuccess = { it }
        )

        chat = newChat

        _state.value = ActiveChatUiState.DisplayingResponse(
            response = responseText,
        )

        // if is the first message save the chat
        if (chat.size <= 2) {
            repository.saveChat(newChat)
        }
    }

    fun onSendMessage(messageText: String) {
        if (messageText.isBlank()) return

        val currentState = _state.value

        if (currentState is ActiveChatUiState.Idle) {
            val newChat = chat.appendUserMessage(messageText.trimEnd()).fold(
                onFailure = {
                    _state.value = ActiveChatUiState.DisplayError(
                        message = "Failed to append message: ${it.message}",
                        severity = Severity.CRITICAL,
                    )
                    return
                },
                onSuccess = { it }
            )

            val userMessage = newChat.last { it is MessageUser } as MessageUser

            chat = newChat
            _state.value = ActiveChatUiState.WaitingResponse(
                messageSent = userMessage,
            )

            sendMessage()
        }
    }

    fun onCancel() {
        val currentState = _state.value
        if (currentState is ActiveChatUiState.WaitingResponse
            || currentState is ActiveChatUiState.DisplayingResponse
        ) {
            val lastUserMessage = chat.lastOrNull { it is MessageUser }

            val newChat = if (lastUserMessage != null) {
                chat.removeCascade(lastUserMessage).fold(
                    onFailure = {
                        onError("Failed to remove message: ${it.message}")
                        chat
                    },
                    onSuccess = { it }
                )
            } else {
                chat
            }

            chat = newChat
            _response.value = null
            _state.value = ActiveChatUiState.Idle
        }
    }

    fun onCameraClick() {
        TODO("Implement camera click: transition to CameraCapture")
    }

    fun onError(errorMessage: String) {
        TODO("Implement error handling for: $errorMessage")
    }

    fun onRendered() {
        val currentState = _state.value
        if (currentState is ActiveChatUiState.DisplayingResponse) {
            _response.value = null
            _state.value = ActiveChatUiState.Idle
        }
    }

    companion object {
        fun factory(activeChatId: Int?, chatRepository: ChatRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    ActiveChatViewModel(activeChatId, chatRepository)
                }
            }
    }
}
