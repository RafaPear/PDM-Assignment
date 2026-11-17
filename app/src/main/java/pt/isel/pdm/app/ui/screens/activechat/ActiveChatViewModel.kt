package pt.isel.pdm.app.ui.screens.activechat

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pt.isel.pdm.app.ui.screens.BasicViewModel
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.ChatRepository

sealed interface ActiveChatUiState {
    val chat: Chat

    data class Idle(
        override val chat: Chat,
    ) : ActiveChatUiState

    data class Typing(
        override val chat: Chat,
        val inputText: String,
    ) : ActiveChatUiState

    data class WaitingResponse(
        override val chat: Chat,
        val currentInput: String,
    ) : ActiveChatUiState

    data class DisplayingResponse(
        override val chat: Chat,
    ) : ActiveChatUiState

    data class DisplayError(
        override val chat: Chat,
        val errorMessage: String,
    ) : ActiveChatUiState
}

class ActiveChatViewModel private constructor(
    chat: Chat,
    private val repository: ChatRepository,
) : BasicViewModel() {
    private val _state = MutableStateFlow<ActiveChatUiState>(ActiveChatUiState.Idle(chat))
    val state: StateFlow<ActiveChatUiState> = _state.asStateFlow()

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            saveChat()
        }
    }

    private suspend fun saveChat() {
        repository.saveChat(_state.value.chat)
    }

    fun onInputTextChange(newText: String) {
        val currentState = _state.value
        if (currentState is ActiveChatUiState.Idle) {
            _state.value = ActiveChatUiState.Typing(currentState.chat, newText)
        } else if (currentState is ActiveChatUiState.Typing) {
            _state.value = currentState.copy(inputText = newText)
        }
    }

    fun onSendMessage() {
        val currentState = _state.value
        if (currentState is ActiveChatUiState.Typing) {
            _state.value = ActiveChatUiState.WaitingResponse(
                chat = currentState.chat,
                currentInput = currentState.inputText,
            )

            viewModelScope.launch {
                // TODO Send message
            }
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
            _state.value = ActiveChatUiState.Idle(currentState.chat)
        }
    }

    companion object {
        fun factory(chat: Chat, chatRepository: ChatRepository): ActiveChatViewModel {
            return ActiveChatViewModel(chat, chatRepository)
        }
    }
}
