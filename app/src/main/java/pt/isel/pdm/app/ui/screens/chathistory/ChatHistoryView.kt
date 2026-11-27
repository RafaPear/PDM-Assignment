package pt.isel.pdm.app.ui.screens.chathistory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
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
import pt.isel.pdm.app.ui.utils.LoadingPage
import pt.isel.pdm.core.Chat

object ChatHistoryTestTags {
    const val LIST = "ChatHistoryList"
    const val EMPTY = "ChatHistoryEmptyView"
    const val LOADING = "ChatHistoryLoadingView"
}

@Composable
fun ChatHistoryView(
    modifier: Modifier = Modifier,
    state: ChatHistoryUiState,
    onBack: (() -> Unit)? = null,
    onOpenDrawer: (() -> Unit)? = null,
    onChatSelected: (chatId: Int) -> Unit,
    onNewChat: () -> Unit,
    onLoadNextPage: () -> Unit = {},
    onRemoveChat: (chatId: Int) -> Unit = {},
    onRetry: () -> Unit = {},
    newChatButtonColor: Color = MaterialTheme.colorScheme.primary,
) {
    AppScreen(
        title = stringResource(R.string.chat_history),
        onBack = onBack,
        onOpenDrawer = onOpenDrawer,
        error = state as? AppError,
        onDismissError = onRetry,
        floatingActionButton = {
            FloatingActionButton(
                modifier = modifier,
                onClick = onNewChat,
                containerColor = newChatButtonColor,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.new_chat))
            }
        },
    ) { innerPadding ->
        when (state) {
            is ChatHistoryUiState.Loading -> {
                LoadingPage(
                    modifier = Modifier
                        .padding(innerPadding)
                        .testTag(ChatHistoryTestTags.LOADING),
                    description = stringResource(R.string.loading),
                )
            }

            is ChatHistoryUiState.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .testTag(ChatHistoryTestTags.EMPTY),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.no_previous_conversations),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            is ChatHistoryUiState.ShowChats -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    ChatHistoryShowChatsView(
                        modifier = Modifier.weight(1f),
                        isLoadingNextPage = state.isLoadingNextPage,
                        chats = state.chats,
                        onChatSelected = onChatSelected,
                        onRemoveChat = onRemoveChat,
                        onLoadNextPage = onLoadNextPage,
                    )
                }
            }

            is ChatHistoryUiState.Error -> {
                // Handled by AppScreen error dialog
            }
        }
    }
}

@Composable
fun ChatHistoryShowChatsView(
    modifier: Modifier = Modifier,
    isLoadingNextPage: Boolean,
    chats: List<Chat>,
    onChatSelected: (chatId: Int) -> Unit,
    onRemoveChat: (chatId: Int) -> Unit,
    onLoadNextPage: () -> Unit,
) {
    val listState = rememberLazyListState()
    val overscrollEffect = rememberOverscrollEffect()

    LaunchedEffect(listState, chats.size) {
        snapshotFlow {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastVisibleItem != null && lastVisibleItem.index >= chats.size - 2
        }
            // Emits only when the threshold state changes (false -> true or true -> false)
            .distinctUntilChanged()
            .collect { shouldLoad ->
                if (shouldLoad) {
                    onLoadNextPage()
                }
            }
    }

    val loadingPullThreshold = with(LocalDensity.current) {
        LOADING_PULL_THRESHOLD.toPx()
    }
    var loadingPullDistance by remember(chats.size) { mutableFloatStateOf(0f) }
    val showLoadingIndicator = loadingPullDistance >= loadingPullThreshold
    val loadingPullConnection = remember(isLoadingNextPage, loadingPullThreshold) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (isLoadingNextPage && source == NestedScrollSource.UserInput) {
                    if (consumed.y > 0f) {
                        loadingPullDistance = 0f
                    }
                    if (available.y < 0f) {
                        loadingPullDistance =
                            (loadingPullDistance - available.y * (1f - LOADING_SCROLL_RESISTANCE))
                                .coerceAtMost(loadingPullThreshold)
                        return Offset(0f, available.y * LOADING_SCROLL_RESISTANCE)
                    }
                }
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(isLoadingNextPage) {
        if (!isLoadingNextPage) loadingPullDistance = 0f // reset loadingPullDistance
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag(ChatHistoryTestTags.LIST)
            .nestedScroll(loadingPullConnection),
        state = listState,
        overscrollEffect = if (isLoadingNextPage) null else overscrollEffect,
        contentPadding = PaddingValues(MaterialTheme.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(
            items = chats,
            key = { chat -> chat.id },
            contentType = { "chat_item" },
        ) { chat ->
            ChatHistoryItem(
                chat = chat,
                onClick = { onChatSelected(chat.id) },
                onDelete = { onRemoveChat(chat.id) },
            )
        }

        if (isLoadingNextPage && showLoadingIndicator) {
            item(
                contentType = { "loading_item" },
            ) {
                @OptIn(ExperimentalMaterial3ExpressiveApi::class)
                LoadingIndicator(
                    modifier = Modifier
                        .padding(MaterialTheme.spacing.medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }


}

private val LOADING_PULL_THRESHOLD = 64.dp
private const val LOADING_SCROLL_RESISTANCE = 0.75f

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
            },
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
fun ChatHistoryViewLoadingNextPagePreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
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
