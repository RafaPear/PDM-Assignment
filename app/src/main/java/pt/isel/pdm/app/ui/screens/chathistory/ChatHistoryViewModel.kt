package pt.isel.pdm.app.ui.screens.chathistory

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import pt.isel.pdm.app.ui.screens.BasicViewModel
import pt.isel.pdm.core.Chat

sealed interface ChatHistoryUiState {
    data object Loading : ChatHistoryUiState
    data object Empty : ChatHistoryUiState
    data class ShowChats(val chats: List<Chat>) : ChatHistoryUiState
}

class ChatHistoryViewModel : BasicViewModel() {

    private val _state = MutableStateFlow<ChatHistoryUiState>(ChatHistoryUiState.Loading)
    val state: StateFlow<ChatHistoryUiState> = _state.asStateFlow()

    fun loadChats() {
        TODO("Implement chat loading logic")
    }

    fun onNewChat() {
        TODO("Implement new chat creation transition")
    }

    fun onChatSelected(chatId: Int) {
        TODO("Implement chat selection transition for chat $chatId")
    }
}
