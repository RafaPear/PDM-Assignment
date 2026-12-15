package pt.isel.pdm.ui.screens.activeChat

import androidx.lifecycle.viewmodel.CreationExtras
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.app.ui.screens.activechat.viewModel.ActiveChatViewModel
import pt.isel.pdm.core.Chat
import pt.isel.pdm.utils.onFailure

internal fun createTestChat(
    id: Int = 1,
    title: String = "Test chat",
    history: List<String> = listOf("Hello", "Hi there"),
): Chat = Chat.restore(id, title, history).onFailure { error("Invalid test chat history: $it") }

internal fun createTestViewModel(
    repository: FakeChatRepository = FakeChatRepository(),
    activeChatId: Int? = null,
): ActiveChatViewModel = ActiveChatViewModel.factory(
    activeChatId = activeChatId,
    chatRepository = repository,
).create(
    ActiveChatViewModel::class.java,
    CreationExtras.Empty,
)
