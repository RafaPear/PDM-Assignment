package pt.isel.pdm.app.ui.screens.chathistory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import kotlinx.coroutines.flow.distinctUntilChanged
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.appScaffold.AppScreen
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.screens.chathistory.utils.ChatHistoryItem
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.spacing
import pt.isel.pdm.core.Chat

object ChatHistoryTestTags {
    const val LIST = "ChatHistoryList"
    const val EMPTY = "ChatHistoryEmptyView"
    const val NEW_CHAT_FAB = "ChatHistoryNewChatFab"
    fun chatItem(id: Int) = "ChatHistoryItem_$id"
    fun deleteChat(id: Int) = "ChatHistoryDelete_$id"
    fun skeletonItem(index: Int) = "ChatHistorySkeleton_$index"
}

object ChatHistoryViewColors {
    @Composable
    fun newChatButtonBackground() = MaterialTheme.colorScheme.primary

    @Composable
    fun newChatButtonContent() = MaterialTheme.colorScheme.onPrimary

    @Composable
    fun emptyText() = MaterialTheme.colorScheme.onSurfaceVariant
}

/**
 * Main view component for the chat history screen.
 *
 * Displays previous user conversations in a list, supporting pagination,
 * deletion, creation of new chats, and skeleton loading indicators.
 *
 * The [modifier] is applied to the [FloatingActionButton] to support shared bounds transitions.
 */
@Composable
fun ChatHistoryView(
    state: ChatHistoryUiState,
    onSelectChat: (chatId: Int, pageSize: Int) -> Unit,
    onNewChat: () -> Unit,
    onBack: () -> Unit,
    onLoadNextPage: () -> Unit,
    onDeleteChat: (chatId: Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    newChatButtonColor: Color = ChatHistoryViewColors.newChatButtonBackground(),
) {
    AppScreen(
        title = stringResource(R.string.chat_history),
        onBack = onBack,
        error = state as? AppError,
        onDismissError = onRetry,
        floatingActionButton = {
            FloatingActionButton(
                modifier = modifier.testTag(ChatHistoryTestTags.NEW_CHAT_FAB),
                onClick = onNewChat,
                containerColor = newChatButtonColor,
                contentColor = ChatHistoryViewColors.newChatButtonContent(),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.new_chat),
                )
            }
        },
    ) { innerPadding ->
        when (state) {
            is ChatHistoryUiState.Loading -> {
                ChatHistoryList(
                    chats = emptyList(),
                    innerPadding = innerPadding,
                    onSelectChat = { _, _ -> },
                    onDeleteChat = {},
                    skeletonCount = ChatHistoryViewModel.PAGE_SIZE,
                )
            }

            is ChatHistoryUiState.Empty -> {
                ChatHistoryEmptyContent(innerPadding = innerPadding)
            }

            is ChatHistoryUiState.ShowChats -> {
                val skeletonCount = if (state.isLoadingNextPage) {
                    ChatHistoryViewModel.PAGE_SIZE / 2
                } else {
                    0
                }
                ChatHistoryList(
                    chats = state.chats,
                    innerPadding = innerPadding,
                    onSelectChat = onSelectChat,
                    onDeleteChat = onDeleteChat,
                    skeletonCount = skeletonCount,
                    onLoadNextPage = onLoadNextPage,
                )
            }

            is ChatHistoryUiState.Error -> {
                // Handled by AppScreen error dialog
            }
        }
    }
}

/**
 * Renders the scrollable list of chats and bottom pagination skeleton items.
 */
@Composable
private fun ChatHistoryList(
    chats: List<Chat>,
    innerPadding: PaddingValues,
    onSelectChat: (chatId: Int, pageSize: Int) -> Unit,
    onDeleteChat: (chatId: Int) -> Unit,
    modifier: Modifier = Modifier,
    skeletonCount: Int = 0,
    onLoadNextPage: () -> Unit = {},
) {
    val listState = rememberLazyListState()
    val currentOnLoadNextPage by rememberUpdatedState(onLoadNextPage)

    LaunchedEffect(listState, chats.size) {
        snapshotFlow {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastVisibleItem != null && lastVisibleItem.index >= chats.size - 2
        }
            .distinctUntilChanged()
            .collect { shouldLoad ->
                if (shouldLoad && skeletonCount == 0) {
                    currentOnLoadNextPage()
                }
            }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(all = MaterialTheme.spacing.medium)
            .testTag(ChatHistoryTestTags.LIST),
        state = listState,
        contentPadding = PaddingValues(top = innerPadding.calculateTopPadding()),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(
            items = chats,
            key = { chat -> chat.id },
            contentType = { "chat_item" },
        ) { chat ->
            val pageSize = if (chat.size > ChatHistoryViewModel.PAGE_SIZE) {
                ChatHistoryViewModel.PAGE_SIZE
            } else {
                chat.size
            }

            ChatHistoryItem(
                chat = chat,
                modifier = Modifier.testTag(ChatHistoryTestTags.chatItem(chat.id)),
                deleteButtonModifier = Modifier.testTag(ChatHistoryTestTags.deleteChat(chat.id)),
                onClick = { onSelectChat(chat.id, pageSize) },
                onDelete = { onDeleteChat(chat.id) },
            )
        }

        if (skeletonCount > 0) {
            items(
                count = skeletonCount,
                key = { index -> "skeleton_$index" },
                contentType = { "skeleton_item" },
            ) { index ->
                ChatHistoryItem(
                    chat = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(ChatHistoryTestTags.skeletonItem(index)),
                )
            }
        }
    }
}

/**
 * Renders the empty state placeholder when no previous conversations exist.
 */
@Composable
private fun ChatHistoryEmptyContent(
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(innerPadding)
            .testTag(ChatHistoryTestTags.EMPTY),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.no_previous_conversations),
            style = MaterialTheme.typography.headlineSmall,
            color = ChatHistoryViewColors.emptyText(),
        )
    }
}

// region Previews

@Suppress("UnusedPrivateMember")
@ThemePreviews
@Preview
@Composable
private fun ChatHistoryViewLoadingPreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ChatHistoryView(
            state = ChatHistoryUiState.Loading,
            onSelectChat = { _, _ -> },
            onNewChat = {},
            onBack = {},
            onLoadNextPage = {},
            onDeleteChat = {},
            onRetry = {},
            newChatButtonColor = ChatHistoryViewColors.newChatButtonBackground(),
        )
    }
}

@ThemePreviews
@Preview
@Composable
private fun ChatHistoryViewEmptyPreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ChatHistoryView(
            state = ChatHistoryUiState.Empty,
            onSelectChat = { _, _ -> },
            onNewChat = {},
            onBack = {},
            onLoadNextPage = {},
            onDeleteChat = {},
            onRetry = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
private fun ChatHistoryViewShowChatsPreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    val sampleChats = (1..20).map { index ->
        Chat(
            id = index,
            title = "Chat $index: " + when (index % 5) {
                0 -> stringResource(R.string.chat_history_item_navigation)
                1 -> stringResource(R.string.chat_history_item_coroutines)
                2 -> "Jetpack Compose State & Recomposition"
                3 -> "DataStore vs Room for Persistence"
                else -> "Architecture Components in Android"
            },
        )
    }

    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ChatHistoryView(
            state = ChatHistoryUiState.ShowChats(chats = sampleChats),
            onSelectChat = { _, _ -> },
            onNewChat = {},
            onBack = {},
            onLoadNextPage = {},
            onDeleteChat = {},
            onRetry = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
private fun ChatHistoryViewLoadingNextPagePreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    val sampleChats = (1..10).map { index ->
        Chat(
            id = index,
            title = "Chat $index: " + when (index % 5) {
                0 -> stringResource(R.string.chat_history_item_navigation)
                1 -> stringResource(R.string.chat_history_item_coroutines)
                2 -> "Jetpack Compose State & Recomposition"
                3 -> "DataStore vs Room for Persistence"
                else -> "Architecture Components in Android"
            },
        )
    }

    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ChatHistoryView(
            state = ChatHistoryUiState.ShowChats(
                chats = sampleChats,
                isLoadingNextPage = true,
            ),
            onSelectChat = { _, _ -> },
            onNewChat = {},
            onBack = {},
            onLoadNextPage = {},
            onDeleteChat = {},
            onRetry = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
private fun ChatHistoryViewErrorPreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ChatHistoryView(
            state = ChatHistoryUiState.Error(
                message = "Failed to load chat history.",
                severity = Severity.CRITICAL,
            ),
            onSelectChat = { _, _ -> },
            onNewChat = {},
            onBack = {},
            onLoadNextPage = {},
            onDeleteChat = {},
            onRetry = {},
        )
    }
}

// endregion
