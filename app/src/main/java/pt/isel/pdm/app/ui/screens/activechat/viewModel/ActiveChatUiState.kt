package pt.isel.pdm.app.ui.screens.activechat.viewModel

import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.core.Message.MessageUser

sealed interface ActiveChatUiState {
    data class Loading(val chatId: Int?) : ActiveChatUiState

    data object Idle : ActiveChatUiState

    data class WaitingResponse(val userMessage: MessageUser) : ActiveChatUiState

    data class DisplayingResponse(
        val response: String,
        val userMessage: MessageUser,
        val isDone: Boolean,
    ) :
        ActiveChatUiState

    data class Error(
        override val message: String,
        override val severity: Severity = Severity.CRITICAL,
    ) : ActiveChatUiState, AppError
}
