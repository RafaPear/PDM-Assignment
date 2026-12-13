package pt.isel.pdm.ui.screens.chatHistory

import androidx.lifecycle.viewmodel.CreationExtras
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryViewModel
import pt.isel.pdm.core.Chat
import pt.isel.pdm.utils.fold

internal fun createHistoryTestChat(
    id: Int = 1,
    title: String = "Test chat",
    history: List<String> = listOf("Hello", "Hi there"),
): Chat = Chat.restore(id, title, history).fold(
    onFailure = { error("Invalid test chat history: $it") },
    onSuccess = { it },
)

internal fun createHistoryTestViewModel(
    repository: FakeChatRepository = FakeChatRepository(),
    onChatSelected: (chatId: Int?, pageSize: Int) -> Unit = { _, _ -> },
): ChatHistoryViewModel = ChatHistoryViewModel.factory(
    onChatSelected = onChatSelected,
    chatRepository = repository,
).create(
    ChatHistoryViewModel::class.java,
    CreationExtras.Empty,
)
