package pt.isel.pdm.app.ui.screens.activechat.viewModel

import kotlinx.coroutines.flow.Flow
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.core.Message.MessageUser
import pt.isel.pdm.core.llm.LLMResult

sealed interface ActiveChatUiState {
    data class Loading(val chatId: Int?) : ActiveChatUiState

    data object Idle : ActiveChatUiState

    data class WaitingResponse(val messageSent: MessageUser) : ActiveChatUiState

    data class DisplayingResponse(
        val response: Flow<LLMResult<String>>,
        val userMessage: MessageUser
    ) :
        ActiveChatUiState

    data class Error(
        override val message: String,
        override val severity: Severity = Severity.CRITICAL,
    ) : ActiveChatUiState, AppError
}
