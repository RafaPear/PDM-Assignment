package pt.isel.pdm.app.ui.screens.chathistory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import kotlinx.coroutines.flow.distinctUntilChanged
import pt.isel.pdm.R
import pt.isel.pdm.app.AppScreen
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.screens.chathistory.utils.ChatHistoryItem
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.spacing
import pt.isel.pdm.app.ui.utils.LoadingPage
import pt.isel.pdm.core.Chat

@Composable
fun ChatHistoryView(
    state: ChatHistoryUiState,
    onBack: () -> Unit,
    onChatSelected: (chatId: Int) -> Unit,
    onNewChat: () -> Unit,
    onLoadNextPage: () -> Unit = {},
    onRemoveChat: (chatId: Int) -> Unit = {},
) {
    AppScreen(
        title = stringResource(R.string.chat_history),
        onBack = onBack,
        error = state as? AppError,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNewChat,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.new_chat))
            }
        },
    ) { innerPadding ->
        when (state) {
            is ChatHistoryUiState.Loading -> {
                LoadingPage(
                    modifier = Modifier.padding(innerPadding),
                    description = stringResource(R.string.loading),
                )
            }

            is ChatHistoryUiState.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_previous_conversations),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            is ChatHistoryUiState.ShowChats -> {
                ChatHistoryShowChatsView(
                    modifier = Modifier.padding(innerPadding),
                    chats = state.chats,
                    onChatSelected = onChatSelected,
                    onRemoveChat = onRemoveChat,
                    onLoadNextPage = onLoadNextPage,
                )
            }

            is ChatHistoryUiState.Error -> {
                // Handled by AppScreen error dialog
            }
        }
    }
}

@Composable
fun ChatHistoryShowChatsView(
    modifier: Modifier,
    chats: List<Chat>,
    onChatSelected: (chatId: Int) -> Unit,
    onRemoveChat: (chatId: Int) -> Unit,
    onLoadNextPage: () -> Unit,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(listState, chats.size) {
        snapshotFlow {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastVisibleItem != null && lastVisibleItem.index >= chats.size - 2
        }
            .distinctUntilChanged()
            .collect { shouldLoad ->
                if (shouldLoad) {
                    onLoadNextPage()
                }
            }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(MaterialTheme.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        items(chats) { chat ->
            ChatHistoryItem(
                chat = chat,
                onClick = { onChatSelected(chat.id) },
                onDelete = { onRemoveChat(chat.id) },
            )
        }
    }
}

@ThemePreviews
@Preview
@Composable
fun ChatHistoryViewLoadingPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ChatHistoryView(
            state = ChatHistoryUiState.Loading,
            onBack = {},
            onChatSelected = {},
            onNewChat = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
fun ChatHistoryViewEmptyPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ChatHistoryView(
            state = ChatHistoryUiState.Empty,
            onBack = {},
            onChatSelected = {},
            onNewChat = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
fun ChatHistoryViewShowChatsPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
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
            }
        )
    }

    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ChatHistoryView(
            state = ChatHistoryUiState.ShowChats(chats = sampleChats),
            onBack = {},
            onChatSelected = {},
            onNewChat = {},
        )
    }
}

@ThemePreviews
@Preview
@Composable
fun ChatHistoryViewErrorPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ChatHistoryView(
            state = ChatHistoryUiState.Error(
                message = "Failed to load chat history.",
                severity = Severity.CRITICAL,
            ),
            onBack = {},
            onChatSelected = {},
            onNewChat = {},
        )
    }
}
