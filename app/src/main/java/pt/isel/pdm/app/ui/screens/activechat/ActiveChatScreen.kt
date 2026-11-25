package pt.isel.pdm.app.ui.screens.activechat

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.app.ui.screens.drawer.AppDrawerContent
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.fold

@Composable
fun ActiveChatScreen(
    modifier: Modifier = Modifier,
    viewModel: ActiveChatViewModel,
    onSelectChat: (Int) -> Unit,
    // onDeleteChat: (Int) -> Unit, TODO: Implement
    onNavigateToSettings: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNewChat: () -> Unit,
) {
    val currentState = viewModel.state.collectAsStateWithLifecycle().value
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val chatsPaged = viewModel.getChatPaged(pageSize = 20)
        .collectAsStateWithLifecycle(initialValue = emptyList()).value


    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            AppDrawerContent(
                chats = chatsPaged,
                activeChatId = viewModel.chat.id.takeIf { it > 0 },
                onNewChat = onNewChat,
                onSelectChat = onSelectChat,
                onNavigateToSettings = onNavigateToSettings,
                onNavigateToAbout = onNavigateToAbout,
            )
        }
    ) {
        ActiveChatView(
            modifier = modifier,
            state = currentState,
            onOpenDrawer = {
                scope.launch {
                    drawerState.open()
                }
            },
            chat = viewModel.chat,
            onNewChat = onNewChat,
            onSendMessage = { text ->
                viewModel.onSendMessage(text)
            },
            onCancel = viewModel::onCancel,
            onRendered = viewModel::onRendered,
        )
    }
}

@ThemePreviews
@Preview
@Composable
fun ActiveChatScreenPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    val dummyChat = Chat.restore(
        id = 1,
        title = "Preview Chat",
        history = listOf(
            "Hello! Can you explain how Jetpack Compose handles state?",
            "Sure! In Jetpack Compose, state drives the UI. When state changes," +
                    " Compose automatically recomposes only the affected composables.",
            "That sounds efficient. What about StateFlow in ViewModels?",
            "StateFlow is a state-holding observable flow that emits state updates" +
                    " to its collectors, making it ideal for Compose UIs.",
            "Can you explain state machines in mobile apps?",
            "A state machine models an application or screen as a finite set of" +
                    " explicit states and transitions triggered by actions.",
            "How do we handle errors in state machines?",
            "Errors can be represented as distinct error states (e.g. DisplayError)" +
                    " or side effects to show messages.",
            "What about pagination in chat lists?",
            "Pagination loads chat items in chunks or pages," +
                    " keeping memory usage low.",
            "How does LazyColumn handle large chat histories?",
            "LazyColumn only renders the items currently visible on screen," +
                    " reusing item slots dynamically as the user scrolls.",
            "That's awesome! Thanks for explaining everything.",
            "You're very welcome! Let me know if you have any questions.",
        ),
    ).fold(
        onFailure = { Chat(1, "Preview Chat") },
        onSuccess = { it },
    )

    val dummyRepository = FakeChatRepository(listOf(dummyChat))
    val dummyViewModel: ActiveChatViewModel = viewModel(
        factory = ActiveChatViewModel.factory(
            activeChatId = dummyChat.id,
            chatRepository = dummyRepository,
        )
    )


    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatScreen(
            viewModel = dummyViewModel,
            onSelectChat = {},
            onNavigateToSettings = {},
            onNavigateToAbout = {},
            onNewChat = {},
        )
    }
}
