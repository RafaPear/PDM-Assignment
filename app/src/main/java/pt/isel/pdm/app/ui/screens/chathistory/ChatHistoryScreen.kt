package pt.isel.pdm.app.ui.screens.chathistory

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.core.Chat

@Composable
fun ChatHistoryScreen(
    viewModel: ChatHistoryViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    newChatButtonColor: Color = MaterialTheme.colorScheme.primary,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ChatHistoryView(
        modifier = modifier,
        state = state,
        onBack = onBack,
        onSelectChat = { chatId, pageSize -> viewModel.onChatSelected(chatId, pageSize) },
        onNewChat = viewModel::onNewChat,
        onLoadNextPage = viewModel::loadNextPage,
        onDeleteChat = viewModel::onRemoveChat,
        onRetry = viewModel::onRetry,
        newChatButtonColor = newChatButtonColor,
    )
}

@Suppress("UnusedPrivateMember", "ViewModelInjection")
@ThemePreviews
@Preview
@Composable
private fun ChatHistoryScreenPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    val sampleChats = (1..15).map { index ->
        Chat(id = index, title = "Sample Chat $index")
    }
    val dummyRepository = FakeChatRepository(initialChats = sampleChats)
    val dummyViewModel: ChatHistoryViewModel = viewModel(
        factory = ChatHistoryViewModel.factory(
            onChatSelected = { _, _ -> },
            chatRepository = dummyRepository,
        ),
    )

    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ChatHistoryScreen(
            viewModel = dummyViewModel,
            onBack = {},
        )
    }
}
