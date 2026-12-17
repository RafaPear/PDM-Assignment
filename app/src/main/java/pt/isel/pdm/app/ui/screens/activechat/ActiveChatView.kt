package pt.isel.pdm.app.ui.screens.activechat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import pt.isel.pdm.app.ui.screens.activechat.utils.EditingMessageBubble
import pt.isel.pdm.app.ui.screens.activechat.utils.InteractiveMessageBubble
import pt.isel.pdm.app.ui.screens.activechat.utils.LoadingMessageBubble
import pt.isel.pdm.app.ui.screens.activechat.utils.MessageBubble
import pt.isel.pdm.app.ui.screens.activechat.viewModel.ActiveChatUiState
import pt.isel.pdm.app.ui.screens.activechat.viewModel.ResponseAccumulator
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.spacing
import pt.isel.pdm.app.ui.utils.FadingEdge
import pt.isel.pdm.app.ui.utils.fadingEdge
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message
import pt.isel.pdm.utils.Either
import pt.isel.pdm.utils.onFailure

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
    const val STREAMING_RESPONSE = "active_chat_streaming_response"
}

object ActiveChatColors {
    @Composable
    fun screenBackground() = MaterialTheme.colorScheme.background

    @Composable
    fun newChatButton() = MaterialTheme.colorScheme.primary
}

@Composable
fun ActiveChatView(
    state: ActiveChatUiState,
    chat: Chat,
    onOpenDrawer: () -> Unit,
    onSendMessage: (String) -> Unit,
    editMessage: (Message.MessageUser, String) -> Unit,
    deleteMessage: (Message.MessageUser) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    onDismissError: () -> Unit = {},
    skeletonCount: Int = 0,
    onNewChat: () -> Unit = {},
    onAnimationComplete: () -> Unit = {},
    backGroundColor: Color = ActiveChatColors.screenBackground(),
) {
    val isDisplayingResponse = state is ActiveChatUiState.DisplayingResponse
    val isWaiting = state is ActiveChatUiState.WaitingResponse
    val isWaitingOrDisplaying = isWaiting || isDisplayingResponse

    val userMessage =
        if (isDisplayingResponse) state.userMessage
        else if (isWaiting) state.userMessage
        else null

    val streamedResponse = (state as? ActiveChatUiState.DisplayingResponse)?.response ?: ""

    var selectedMessage by remember { mutableStateOf<Message.MessageUser?>(null) }
    var editingMessage by remember { mutableStateOf<Message.MessageUser?>(null) }

    val hasFocusOverlay = selectedMessage != null || editingMessage != null

    Box(modifier = modifier.fillMaxSize()) {
        AppScreen(
            modifier = Modifier
                .testTag(ActiveChatTestTags.SCREEN_CONTENT),
            backGroundColor = backGroundColor,
            onBack = null,
            onOpenDrawer = onOpenDrawer,
            error = state as? AppError,
            onDismissError = onDismissError,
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
                    enabled = state is ActiveChatUiState.Idle && !hasFocusOverlay,
                    onSendMessage = onSendMessage,
                    onCancel = onCancel,
                    isSending = isWaitingOrDisplaying,
                )
            },
        ) { innerPadding ->
            when (state) {
                is ActiveChatUiState.Loading -> {
                    val count = if (skeletonCount > 0) {
                        skeletonCount
                    } else {
                        DEFAULT_SKELETON_COUNT
                    }

                    ActiveChatMessageList(
                        modifier = Modifier.testTag(ActiveChatTestTags.MESSAGE_LIST),
                        userMessage = null,
                        chat = null,
                        isWaiting = isWaiting,
                        isDisplaying = isDisplayingResponse,
                        streamedResponse = "",
                        innerPadding = innerPadding,
                        skeletonCount = count,
                        selectedMessage = null,
                        onLongPressUserMessage = {},
                        onEditUserMessage = {},
                        onDeleteUserMessage = {},
                        onAnimationComplete = {},
                    )
                }

                else -> {
                    ActiveChatMessageList(
                        modifier = Modifier.testTag(ActiveChatTestTags.MESSAGE_LIST),
                        userMessage = userMessage,
                        chat = chat,
                        isWaiting = isWaiting,
                        isDisplaying = isDisplayingResponse,
                        streamedResponse = streamedResponse,
                        innerPadding = innerPadding,
                        selectedMessage = selectedMessage,
                        onLongPressUserMessage = { msg ->
                            selectedMessage = if (selectedMessage == msg) null else msg
                        },
                        onEditUserMessage = { msg ->
                            selectedMessage = null
                            editingMessage = msg
                        },
                        onDeleteUserMessage = { msg ->
                            selectedMessage = null
                            deleteMessage(msg)
                        },
                        onAnimationComplete = onAnimationComplete,
                    )
                }
            }
        }

        editingMessage?.let { targetMessage ->
            EditingMessageBubble(
                message = targetMessage,
                onDismiss = { editingMessage = null },
                onSendEdit = { msg, updatedText ->
                    editingMessage = null
                    editMessage(msg, updatedText)
                },
            )
        }
    }
}

@Composable
private fun ActiveChatMessageList(
    chat: Chat?,
    userMessage: Message.MessageUser?,
    isDisplaying: Boolean,
    isWaiting: Boolean,
    streamedResponse: String,
    innerPadding: PaddingValues,
    selectedMessage: Message.MessageUser?,
    onLongPressUserMessage: (Message.MessageUser) -> Unit,
    onEditUserMessage: (Message.MessageUser) -> Unit,
    onDeleteUserMessage: (Message.MessageUser) -> Unit,
    modifier: Modifier = Modifier,
    skeletonCount: Int = 0,
    onAnimationComplete: () -> Unit,
) {
    val listState = rememberLazyListState()
    val messages = buildVisibleMessages(
        chat = chat,
        userMessage = userMessage,
        isDisplaying = isDisplaying,
        streamedResponse = streamedResponse,
    )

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
        if (isDisplaying || isWaiting) {
            item(key = "streaming_response") {
                if (isWaiting) {
                    LoadingMessageBubble(
                        isUser = false,
                        modifier = Modifier.testTag(
                            ActiveChatTestTags.loadingMessage(0),
                        ),
                    )
                } else {
                    MessageBubble(
                        text = streamedResponse,
                        modifierText = Modifier.testTag(
                            ActiveChatTestTags.STREAMING_RESPONSE,
                        ),
                        isAnimated = true,
                        isUser = false,
                        onAnimationComplete = onAnimationComplete,
                    )
                }
            }
        }

        if (messages.isNotEmpty()) {
            itemsIndexed(
                items = messages,
                key = { index, _ -> index },
            ) { index, message ->
                val testTag = if (message is Message.MessageUser) {
                    ActiveChatTestTags.userMessage(index)
                } else {
                    ActiveChatTestTags.assistantMessage(index)
                }

                val isUser = message is Message.MessageUser
                val isSelected = isUser && selectedMessage == message

                InteractiveMessageBubble(
                    text = message.content,
                    isUser = isUser,
                    isSelected = isSelected,
                    isAnySelected = selectedMessage != null,
                    onLongPress = {
                        if (message is Message.MessageUser) {
                            onLongPressUserMessage(message)
                        }
                    },
                    onEditClick = {
                        if (message is Message.MessageUser) {
                            onEditUserMessage(message)
                        }
                    },
                    onDeleteClick = {
                        if (message is Message.MessageUser) {
                            onDeleteUserMessage(message)
                        }
                    },
                    modifierText = Modifier.testTag(testTag),
                    onAnimationComplete = {},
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
                    modifier = Modifier.testTag(
                        ActiveChatTestTags.loadingMessage(index),
                    ),
                )
            }
        }
    }
}


private fun buildVisibleMessages(
    chat: Chat?,
    userMessage: Message.MessageUser?,
    isDisplaying: Boolean,
    streamedResponse: String,
): List<Message> {
    if (chat == null) return emptyList()

    val history = chat.toList().toMutableList()
    if (isDisplaying && userMessage != null) {
        if (
            history.lastOrNull() is Message.MessageAssistant &&
            history.last().content == streamedResponse
        ) {
            history.removeAt(history.lastIndex)
        }
        if (
            history.lastOrNull() is Message.MessageUser &&
            history.last().content == userMessage.content
        ) {
            history.removeAt(history.lastIndex)
        }
    }

    return buildList {
        if (userMessage != null) add(userMessage)
        addAll(history.asReversed())
    }
}

private fun createDummyChat(): Chat = Chat.restore(
    id = 1,
    title = "Preview Chat",
    history = listOf(
        "Hello! Can you help me with Jetpack Compose?",
        "Sure! Jetpack Compose is Android's modern toolkit for building native UI.",
    ),
).onFailure { Chat(1, "Preview Chat") }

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
            editMessage = { _, _ -> },
            deleteMessage = {},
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
            editMessage = { _, _ -> },
            deleteMessage = {},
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
            editMessage = { _, _ -> },
            deleteMessage = {},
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
    val dummyUserMessage =
        dummyChat.last { it is Message.MessageUser } as Message.MessageUser

    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatView(
            state = ActiveChatUiState.WaitingResponse(
                userMessage = dummyUserMessage,
            ),
            chat = dummyChat,
            onOpenDrawer = {},
            onSendMessage = {},
            onCancel = {},
            editMessage = { _, _ -> },
            deleteMessage = {},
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

    val response = ResponseAccumulator().apply {
        accept(Either.Success("Sure! Jetpack Compose is Android's modern toolkit."))
    }

    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatView(
            state = ActiveChatUiState.DisplayingResponse(
                response = response.text(),
                userMessage = Message.MessageUser("I m from display state", dummyChat.id),
                isDone = true,
            ),
            chat = dummyChat,
            onOpenDrawer = {},
            onSendMessage = {},
            onCancel = {},
            editMessage = { _, _ -> },
            deleteMessage = {},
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
            editMessage = { _, _ -> },
            deleteMessage = {},
        )
    }
}
