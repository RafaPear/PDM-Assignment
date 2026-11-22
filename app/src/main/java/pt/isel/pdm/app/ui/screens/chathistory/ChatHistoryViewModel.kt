package pt.isel.pdm.app.ui.screens.chathistory

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.BasicViewModel
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.repositorys.ChatRepository

private const val DEFAULT_PAGE_SIZE = 20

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

    fun loadChats() = viewModelScope.launch {
        val chats = chatRepository.getChatsPaged(0, DEFAULT_PAGE_SIZE).getOrNull().orEmpty()
        _state.value = if (chats.isEmpty()) {
            ChatHistoryUiState.Empty
        } else {
            ChatHistoryUiState.ShowChats(chats)
        }
    }

    fun onNewChat() {
        TODO("Implement new chat creation transition")
    }

    fun onChatSelected(chatId: Int) {
        TODO("Implement chat selection transition for chat $chatId")
    }
}
