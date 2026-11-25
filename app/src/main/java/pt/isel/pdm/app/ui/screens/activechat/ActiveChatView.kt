package pt.isel.pdm.app.ui.screens.activechat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import pt.isel.pdm.R
import pt.isel.pdm.app.AppScreen
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.screens.activechat.utils.ChatInputBar
import pt.isel.pdm.app.ui.screens.activechat.utils.MessageBubble
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.spacing
import pt.isel.pdm.app.ui.utils.LoadingPage
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message
import pt.isel.pdm.core.fold

@Composable
fun ActiveChatView(
    state: ActiveChatUiState,
    chat: Chat,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onCancel: () -> Unit,
    onRendered: () -> Unit = {},
) {
    val isWaitingOrDisplaying =
        state is ActiveChatUiState.WaitingResponse || state is ActiveChatUiState.DisplayingResponse
    val isDisplayingResponse = state is ActiveChatUiState.DisplayingResponse

    val isLoading = state is ActiveChatUiState.Loading

    AppScreen(
        title = stringResource(R.string.active_chat),
        onBack = onBack,
        error = state as? AppError,
        bottomBar = {
            if (!isLoading) {
                ChatInputBar(
                    onSendMessage = onSendMessage,
                    onCancel = onCancel,
                    isSending = isWaitingOrDisplaying,
                )
            }
        }
    ) { innerPadding ->
        when (state) {
            is ActiveChatUiState.Loading -> {
                LoadingPage(
                    modifier = Modifier.padding(innerPadding),
                    description = stringResource(R.string.loading),
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = MaterialTheme.spacing.medium),
                    state = rememberLazyListState(),
                    verticalArrangement = Arrangement.spacedBy(
                        MaterialTheme.spacing.medium,
                        Alignment.Bottom,
                    ),
                ) {
                    itemsIndexed(
                        chat.toList(),
                        key = { index, _ -> index }
                    ) { index, message ->
                        val isAnimated =
                            index == chat.size - 1 && isDisplayingResponse && message !is Message.MessageUser
                        MessageBubble(
                            text = message.content,
                            isUser = message is Message.MessageUser,
                            isAnimated = isAnimated,
                            onAnimationComplete = if (isAnimated) onRendered else null,
                        )
                    }
                }
            }
        }
    }
}

private fun createDummyChat(): Chat = Chat.restore(
    id = 1,
    title = "Preview Chat",
    history = listOf(
        "Hello! Can you help me with Jetpack Compose?",
        "Sure! Jetpack Compose is Android's modern toolkit for building native UI.",
    ),
).fold(
    onFailure = { Chat(1, "Preview Chat") },
    onSuccess = { it },
)

@ThemePreviews
@Preview
@Composable
fun ActiveChatViewLoadingPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    val dummyChat = createDummyChat()
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatView(
            state = ActiveChatUiState.Loading(chatId = 1),
            chat = dummyChat,
            onBack = {},
            onSendMessage = {},
            onCancel = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
fun ActiveChatViewIdlePreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    val dummyChat = createDummyChat()
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatView(
            state = ActiveChatUiState.Idle,
            chat = dummyChat,
            onBack = {},
            onSendMessage = {},
            onCancel = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
fun ActiveChatViewWaitingResponsePreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    val dummyChat = createDummyChat()
    val dummyUserMessage = dummyChat.last { it is Message.MessageUser } as Message.MessageUser
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatView(
            state = ActiveChatUiState.WaitingResponse(messageSent = dummyUserMessage),
            chat = dummyChat,
            onBack = {},
            onSendMessage = {},
            onCancel = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
fun ActiveChatViewDisplayingResponsePreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    val dummyChat = createDummyChat()
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatView(
            state = ActiveChatUiState.DisplayingResponse(
                response = "Sure! Jetpack Compose is Android's modern toolkit for building native UI.",
            ),
            chat = dummyChat,
            onBack = {},
            onSendMessage = {},
            onCancel = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
fun ActiveChatViewDisplayErrorPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    val dummyChat = createDummyChat()
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatView(
            state = ActiveChatUiState.Error(
                message = "Failed to connect to assistant service.",
                severity = Severity.CRITICAL,
            ),
            chat = dummyChat,
            onBack = {},
            onSendMessage = {},
            onCancel = {},
        )
    }
}
