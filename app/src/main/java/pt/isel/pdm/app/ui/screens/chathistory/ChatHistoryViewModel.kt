package pt.isel.pdm.app.ui.screens.chathistory

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.BasicViewModel
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.repositorys.ChatRepository

sealed interface ChatHistoryUiState {
    data object Loading : ChatHistoryUiState
    data object Empty : ChatHistoryUiState
    data class ShowChats(val chats: List<Chat>) : ChatHistoryUiState
    data class Error(
        override val message: String,
        override val severity: Severity = Severity.CRITICAL,
    ) : ChatHistoryUiState, AppError
}

class ChatHistoryViewModel(
    private val chatRepository: ChatRepository,
) : BasicViewModel() {

    private val _state = MutableStateFlow<ChatHistoryUiState>(ChatHistoryUiState.Loading)
    val state: StateFlow<ChatHistoryUiState> = _state.asStateFlow()

    fun loadChats(page: Int = 0, pageSize: Int) = viewModelScope.launch {
        val chats = chatRepository.getChatsPaged(page, pageSize).getOrElse {
            _state.value = ChatHistoryUiState.Error(it.message ?: "Unknown error")
            return@launch
        }

        _state.value = if (chats.isEmpty()) {
            ChatHistoryUiState.Empty
        } else {
            ChatHistoryUiState.ShowChats(chats)
        }
    }

    fun onNewChat() = viewModelScope.launch {
        // Do not create a new chat in memory here; just transition to the activeChat screen.
        // Once the chat is no longer empty, save it there.
        TODO("Implement new chat transition")
    }

    fun onChatSelected(chatId: Int) {
        TODO("Implement chat selection transition for chat $chatId")
    }

    companion object {
        fun factory(chatRepository: ChatRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    ChatHistoryViewModel(chatRepository)
                }
            }
    }
}
