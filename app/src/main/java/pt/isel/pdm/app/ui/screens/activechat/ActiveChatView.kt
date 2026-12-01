package pt.isel.pdm.app.ui.screens.activechat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.appScaffold.AppScreen
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.screens.activechat.utils.ChatInputBar
import pt.isel.pdm.app.ui.screens.activechat.utils.LoadingMessageBubble
import pt.isel.pdm.app.ui.screens.activechat.utils.MessageBubble
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.spacing
import pt.isel.pdm.app.ui.utils.FadingEdge
import pt.isel.pdm.app.ui.utils.fadingEdge
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message
import pt.isel.pdm.utils.fold

private const val DEFAULT_SKELETON_COUNT = 10

object ActiveChatTestTags {
    const val SCREEN_CONTENT = "active_chat_screen_content"
    const val NEW_CHAT_BUTTON = "active_chat_new_chat_button"
    const val MESSAGE_INPUT = "active_chat_message_input"
    const val SEND_BUTTON = "active_chat_send_button"
    const val CANCEL_BUTTON = "active_chat_cancel_button"
    fun userMessage(index: Int) = "active_chat_user_message_$index"
    fun assistantMessage(index: Int) = "active_chat_assistant_message_$index"
    fun loadingMessage(index: Int) = "active_chat_loading_message_$index"
    const val MESSAGE_LIST = "active_chat_message_list"
}

object ActiveChatColors {
    @Composable
    fun screenBackground() = MaterialTheme.colorScheme.background

    @Composable
    fun newChatButton() = MaterialTheme.colorScheme.primary
}

/**
 * Main view component for the active chat screen.
 *
 * Displays the message history of a [Chat], handles user input via [ChatInputBar],
 * and shows skeleton loading or error states based on [ActiveChatUiState].
 */
@Composable
fun ActiveChatView(
    state: ActiveChatUiState,
    chat: Chat,
    onOpenDrawer: () -> Unit,
    onSendMessage: (String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    skeletonCount: Int = 0,
    onNewChat: () -> Unit = {},
    onRender: () -> Unit = {},
    backGroundColor: Color = ActiveChatColors.screenBackground(),
) {
    val isWaitingOrDisplaying =
        state is ActiveChatUiState.WaitingResponse || state is ActiveChatUiState.DisplayingResponse
    val isDisplayingResponse = state is ActiveChatUiState.DisplayingResponse
    val isLoading = state is ActiveChatUiState.Loading

    AppScreen(
        modifier = modifier.testTag(ActiveChatTestTags.SCREEN_CONTENT),
        backGroundColor = backGroundColor,
//        title = chat.title.ifBlank { stringResource(R.string.active_chat) },
        onBack = null,
        onOpenDrawer = onOpenDrawer,
        error = state as? AppError,
        actions = {
            IconButton(
                onClick = onNewChat,
                modifier = Modifier.testTag(ActiveChatTestTags.NEW_CHAT_BUTTON),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.new_chat),
                    tint = ActiveChatColors.newChatButton(),
                )
            }
        },
        bottomBar = {
            ChatInputBar(
                modifier = Modifier
                    .fadingEdge(
                        FadingEdge.BOTTOM,
                        backGroundColor,
                        extraFadeHeight = 1f,
                    )
                    .navigationBarsPadding()
                    .padding(MaterialTheme.spacing.medium),
                enabled = !isLoading,
                onSendMessage = onSendMessage,
                onCancel = onCancel,
                isSending = isWaitingOrDisplaying,
            )
        },
    ) { innerPadding ->
        when (state) {
            is ActiveChatUiState.Loading -> {
                val count = if (skeletonCount > 0)
                    skeletonCount
                else DEFAULT_SKELETON_COUNT
                ActiveChatMessageList(
                    modifier = Modifier.testTag(ActiveChatTestTags.MESSAGE_LIST),
                    chat = null,
                    isDisplayingResponse = false,
                    onRender = {},
                    innerPadding = innerPadding,
                    skeletonCount = count,
                )
            }

            else -> {
                ActiveChatMessageList(
                    modifier = Modifier.testTag(ActiveChatTestTags.MESSAGE_LIST),
                    chat = chat,
                    isDisplayingResponse = isDisplayingResponse,
                    onRender = onRender,
                    innerPadding = innerPadding,
                    skeletonCount = 0,
                )
            }
        }
    }
}

/**
 * Displays the list of messages in reverse layout (newest at bottom).
 */
@Composable
private fun ActiveChatMessageList(
    chat: Chat?,
    isDisplayingResponse: Boolean,
    onRender: () -> Unit,
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier,
    skeletonCount: Int = 0,
) {
    val listState = rememberLazyListState()
    val messages = chat?.toList()?.reversed()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(MaterialTheme.spacing.medium),
        state = listState,
        contentPadding = PaddingValues(
            top = innerPadding.calculateTopPadding(),
            bottom = innerPadding.calculateBottomPadding(),
        ),
        verticalArrangement = Arrangement.spacedBy(
            MaterialTheme.spacing.medium,
            Alignment.Top,
        ),
        reverseLayout = true,
    ) {
        if (messages != null) {
            itemsIndexed(
                items = messages,
                key = { index, _ -> index },
            ) { index, message ->
                val testTag = if (message is Message.MessageUser)
                    ActiveChatTestTags.userMessage(index)
                else
                    ActiveChatTestTags.assistantMessage(index)

                val isAnimated =
                    index == 0 && isDisplayingResponse && message !is Message.MessageUser
                MessageBubble(
                    text = message.content,
                    modifierText = Modifier.testTag(testTag),
                    isUser = message is Message.MessageUser,
                    isAnimated = isAnimated,
                    onAnimationComplete = if (isAnimated) onRender else null,
                )
            }
        }

        if (skeletonCount > 0) {
            items(
                count = skeletonCount,
                key = { "loading_$it" },
                contentType = { "loading_item" },
            ) { index ->
                LoadingMessageBubble(
                    isUser = index % 2 == 1,
                    modifier = Modifier.testTag(ActiveChatTestTags.loadingMessage(index))
                )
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
private fun ActiveChatViewLoadingPreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    val dummyChat = createDummyChat()
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatView(
            state = ActiveChatUiState.Loading(chatId = 1),
            chat = dummyChat,
            onOpenDrawer = {},
            onSendMessage = {},
            onCancel = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
private fun ActiveChatViewSkeletonLoadingPreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    val dummyChat = createDummyChat()
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatView(
            state = ActiveChatUiState.Loading(chatId = 1),
            chat = dummyChat,
            skeletonCount = 5,
            onOpenDrawer = {},
            onSendMessage = {},
            onCancel = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
private fun ActiveChatViewIdlePreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    val dummyChat = createDummyChat()
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatView(
            state = ActiveChatUiState.Idle,
            chat = dummyChat,
            onOpenDrawer = {},
            onSendMessage = {},
            onCancel = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
private fun ActiveChatViewWaitingResponsePreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    val dummyChat = createDummyChat()
    val dummyUserMessage = dummyChat.last { it is Message.MessageUser } as Message.MessageUser
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatView(
            state = ActiveChatUiState.WaitingResponse(messageSent = dummyUserMessage),
            chat = dummyChat,
            onOpenDrawer = {},
            onSendMessage = {},
            onCancel = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
private fun ActiveChatViewDisplayingResponsePreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    val dummyChat = createDummyChat()
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatView(
            state = ActiveChatUiState.DisplayingResponse(
                response = "Sure! Jetpack Compose is Android's modern toolkit for building native UI.",
            ),
            chat = dummyChat,
            onOpenDrawer = {},
            onSendMessage = {},
            onCancel = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
private fun ActiveChatViewDisplayErrorPreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    val dummyChat = createDummyChat()
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatView(
            state = ActiveChatUiState.Error(
                message = "Failed to connect to assistant service.",
                severity = Severity.CRITICAL,
            ),
            chat = dummyChat,
            onOpenDrawer = {},
            onSendMessage = {},
            onCancel = {},
        )
    }
}
