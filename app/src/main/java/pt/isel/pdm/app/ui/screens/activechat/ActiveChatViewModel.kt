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
    val chat: Chat

    data class Idle(
        override val chat: Chat,
    ) : ActiveChatUiState

    data class WaitingResponse(
        override val chat: Chat,
    ) : ActiveChatUiState

    data class DisplayingResponse(
        override val chat: Chat,
        val response: String,
    ) : ActiveChatUiState

    data class DisplayError(
        override val chat: Chat,
        override val message: String,
        override val severity: Severity = Severity.CRITICAL,
    ) : ActiveChatUiState, AppError
}

class ActiveChatViewModel private constructor(
    activeChat: Chat,
    private val repository: ChatRepository,
) : BasicViewModel() {
    private val _state = MutableStateFlow<ActiveChatUiState>(ActiveChatUiState.Idle(activeChat))
    val state: StateFlow<ActiveChatUiState> = _state.asStateFlow()

    private val _response = MutableStateFlow<String?>(null)
    val response: StateFlow<String?> = _response.asStateFlow()

    override fun onCleared() {
        super.onCleared()
        CoroutineScope(Dispatchers.Main.immediate + NonCancellable).launch {
            val currentChat = _state.value.chat
            if (currentChat.size > 0) {
                repository.saveChat(currentChat)
            }
        }
    }

    private fun sendMessage() = viewModelScope.launch {
        val currentState = _state.value

        // TODO: In the future, sending the message to the service will return the AI-generated title
        val responseText = "Response TODO" // TODO send message

        val newChat = currentState.chat.appendAssistantMessage(responseText).fold(
            onFailure = {
                _state.value = ActiveChatUiState.DisplayError(
                    chat = currentState.chat,
                    message = "Failed to append message: ${it.message}",
                    severity = Severity.CRITICAL,
                )
                return@launch
            },
            onSuccess = { it }
        )
        _state.value = ActiveChatUiState.DisplayingResponse(
            chat = newChat,
            response = responseText,
        )

        // if is the first message save the chat
        if (currentState.chat.size <= 1) {
            repository.saveChat(newChat)
        }
    }

    fun onSendMessage(messageText: String) {
        if (messageText.isBlank()) return

        val currentState = _state.value

        if (currentState is ActiveChatUiState.Idle) {
            val newChat = currentState.chat.appendUserMessage(messageText).fold(
                onFailure = {
                    _state.value = ActiveChatUiState.DisplayError(
                        chat = currentState.chat,
                        message = "Failed to append message: ${it.message}",
                        severity = Severity.CRITICAL,
                    )
                    return
                },
                onSuccess = { it }
            )

            _state.value = ActiveChatUiState.WaitingResponse(
                chat = newChat,
            )

            sendMessage()
        }
    }

    fun onCancel() {
        val currentState = _state.value
        if (currentState is ActiveChatUiState.WaitingResponse
            || currentState is ActiveChatUiState.DisplayingResponse
        ) {
            val lastUserMessage = currentState.chat.lastOrNull { it is MessageUser }

            val newChat = if (lastUserMessage != null) {
                currentState.chat.removeCascade(lastUserMessage).fold(
                    onFailure = {
                        onError("Failed to remove message: ${it.message}")
                        currentState.chat
                    },
                    onSuccess = { it }
                )
            } else {
                currentState.chat
            }

            _response.value = null
            _state.value = ActiveChatUiState.Idle(newChat)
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
            _state.value = ActiveChatUiState.Idle(currentState.chat)
        }
    }

    companion object {
        fun factory(activeChat: Chat, chatRepository: ChatRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    ActiveChatViewModel(activeChat, chatRepository)
                }
            }
    }
}
