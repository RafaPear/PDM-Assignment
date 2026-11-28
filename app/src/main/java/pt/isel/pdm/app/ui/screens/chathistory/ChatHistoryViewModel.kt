package pt.isel.pdm.app.ui.screens.chathistory

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.BasicViewModel
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.repositorys.ChatRepository
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

sealed interface ChatHistoryUiState {
    data object Loading : ChatHistoryUiState
    data object Empty : ChatHistoryUiState
    data class ShowChats(
        val chats: List<Chat>,
        val isLoadingNextPage: Boolean = false,
    ) : ChatHistoryUiState

    data class Error(
        override val message: String,
        override val severity: Severity = Severity.CRITICAL,
    ) : ChatHistoryUiState, AppError
}

@OptIn(ExperimentalCoroutinesApi::class)
class ChatHistoryViewModel(
    val onChatSelected: (chatId: Int?, Int) -> Unit,
    private val chatRepository: ChatRepository,
) : BasicViewModel() {

    private enum class Trigger { Start, Retry }

    private val triggers = MutableSharedFlow<Trigger>(extraBufferCapacity = 1)
    private val currentPage = MutableStateFlow(0)

    val state: StateFlow<ChatHistoryUiState> = triggers
        // Emits Trigger.Start when the flow collection begins
        .onStart { emit(Trigger.Start) }
        // Whenever a new trigger is emitted,
        // cancels the previous observation and starts a new one
        .flatMapLatest { _ ->
            // Whenever currentPage changes,
            // cancels the previous page observation and fetches with the new limit
            currentPage.flatMapLatest { page ->
                val limit = (page + 1) * PAGE_SIZE
                chatRepository
                    .getChatsPagedFlow(0, limit)
                    .map { chats ->
                        if (page > 0) {
                            delay(10.seconds) // TODO FOR TEST
                        }
                        if (chats.isEmpty()) ChatHistoryUiState.Empty
                        else ChatHistoryUiState.ShowChats(chats = chats)
                    }
                    // Emits Loading state whenever currentPage or trigger changes, before fetching items
                    .onStart { emit(ChatHistoryUiState.Loading) }
            }
                .catch { e ->
                    emit(ChatHistoryUiState.Error(e.message ?: "Unknown error"))
                }
        }
        // Smoothly preserves previous chats while loading to prevent UI flicker
        .runningFold<ChatHistoryUiState, ChatHistoryUiState?>(null) { previous, next ->
            if (next is ChatHistoryUiState.Loading && previous is ChatHistoryUiState.ShowChats) {
                previous.copy(isLoadingNextPage = true)
            } else {
                next
            }
        }
        .map { it ?: ChatHistoryUiState.Loading }
        // Converts to a StateFlow with initial Loading state;
        // remains active for STOP_TIMEOUT after subscribers disconnect
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT.inWholeMilliseconds),
            initialValue = ChatHistoryUiState.Loading,
        )

    fun loadNextPage() {
        val currentState = state.value
        if (currentState !is ChatHistoryUiState.ShowChats) return

        val currentLimit = (currentPage.value + 1) * PAGE_SIZE
        if (currentState.chats.size >= currentLimit) {
            currentPage.value += 1
        }

    }

    fun onRetry() {
        if (state.value is ChatHistoryUiState.Error) {
            triggers.tryEmit(Trigger.Retry)
        }
    }

    fun onRemoveChat(chatId: Int) = viewModelScope.launch {
        chatRepository.removeChat(chatId)
    }

    fun onNewChat() = onChatSelected(null, 0)

    companion object {
        val STOP_TIMEOUT: Duration = 5.seconds
        const val PAGE_SIZE = 10
        fun factory(
            onChatSelected: (chatId: Int?, Int) -> Unit,
            chatRepository: ChatRepository,
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    ChatHistoryViewModel(
                        onChatSelected = onChatSelected,
                        chatRepository = chatRepository,
                    )
                }
            }
    }
}
