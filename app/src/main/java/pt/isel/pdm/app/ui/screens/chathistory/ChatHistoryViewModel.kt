package pt.isel.pdm.app.ui.screens.chathistory

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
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

const val PAGE_SIZE = 10

@OptIn(ExperimentalCoroutinesApi::class)
class ChatHistoryViewModel(
    val onChatSelected: (chatId: Int?) -> Unit,
    private val chatRepository: ChatRepository,
) : BasicViewModel() {

    private val currentPage = MutableStateFlow(0)

    val state: StateFlow<ChatHistoryUiState> = currentPage
        .flatMapLatest { page ->
            val limit = (page + 1) * PAGE_SIZE
            chatRepository.getChatsPagedFlow(0, limit)
        }
        .map { chats ->
            if (chats.isEmpty())
                ChatHistoryUiState.Empty
            else
                ChatHistoryUiState.ShowChats(chats)
        }
        .catch { e -> // TODO handle error
            emit(ChatHistoryUiState.Error(e.message ?: "Unknown error"))
        }
        .stateIn(
            scope = viewModelScope,
            // Keeps the flow active only while the UI (Compose) is observing it.fg
            // The 5000ms delay prevents restarting the flow during quick configuration changes (e.g. screen rotation).
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ChatHistoryUiState.Loading,
        )

    fun loadNextPage() {
        val currentState = state.value
        if (currentState is ChatHistoryUiState.ShowChats) {
            val currentLimit = (currentPage.value + 1) * PAGE_SIZE
            if (currentState.chats.size >= currentLimit) {
                currentPage.value += 1
            }
        }
    }

    fun onRemoveChat(chatId: Int) = viewModelScope.launch {
        chatRepository.removeChat(chatId)
    }

    fun onNewChat() = onChatSelected(null)

    companion object {
        fun factory(
            onChatSelected: (chatId: Int?) -> Unit,
            chatRepository: ChatRepository,
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    ChatHistoryViewModel(onChatSelected, chatRepository)
                }
            }
    }
}
