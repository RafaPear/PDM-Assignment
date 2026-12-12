package pt.isel.pdm.ui.screens.chathistory

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.app.ui.appScaffold.AppErrorDialogTestTags
import pt.isel.pdm.app.ui.appScaffold.AppScreenTestTags
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryScreen
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryTestTags
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryViewModel
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.repositorys.ChatRepository
import pt.isel.pdm.utils.fold

@RunWith(AndroidJUnit4::class)
class ChatHistoryScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun createViewModel(
        repository: ChatRepository = FakeChatRepository(),
        onChatSelected: (Int?, Int) -> Unit = { _, _ -> },
    ): ChatHistoryViewModel = ChatHistoryViewModel.factory(
        onChatSelected = onChatSelected,
        chatRepository = repository,
    ).create(
        ChatHistoryViewModel::class.java,
        CreationExtras.Empty,
    )

    @Test
    fun chat_history_screen_displays_chats_from_repository() {
        val repository = FakeChatRepository(
            initialChats = listOf(
                Chat(id = 1, title = "Compose Basics"),
                Chat(id = 2, title = "Coroutines Flow"),
            ),
        )
        val viewModel = createViewModel(repository = repository)

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryScreen(
                    viewModel = viewModel,
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.chatItem(1)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Compose Basics").assertIsDisplayed()
        composeTestRule.onNodeWithTag(ChatHistoryTestTags.chatItem(2)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Coroutines Flow").assertIsDisplayed()
    }

    @Test
    fun chat_history_screen_displays_empty_state_when_repository_is_empty() {
        val viewModel = createViewModel(repository = FakeChatRepository())

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryScreen(
                    viewModel = viewModel,
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.EMPTY).assertIsDisplayed()
    }

    @Test
    fun chat_history_screen_deletes_chat_and_updates_ui() {
        val repository = FakeChatRepository(
            initialChats = listOf(Chat(id = 5, title = "Temporary Chat")),
        )
        val viewModel = createViewModel(repository = repository)

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryScreen(
                    viewModel = viewModel,
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.chatItem(5)).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ChatHistoryTestTags.deleteChat(5)).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.chatItem(5)).assertDoesNotExist()
        composeTestRule.onNodeWithTag(ChatHistoryTestTags.EMPTY).assertIsDisplayed()
    }

    @Test
    fun chat_history_screen_selecting_chat_invokes_onChatSelected() {
        val chat = Chat.restore(
            id = 7,
            title = "Selected Chat",
            history = listOf("Hello", "Hi"),
        ).fold(onFailure = { error("Invalid chat") }, onSuccess = { it })
        val repository = FakeChatRepository(initialChats = listOf(chat))
        var selectedId: Int? = null
        var selectedPageSize: Int? = null
        val viewModel = createViewModel(
            repository = repository,
            onChatSelected = { id, pageSize ->
                selectedId = id
                selectedPageSize = pageSize
            },
        )

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryScreen(
                    viewModel = viewModel,
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.chatItem(7)).performClick()

        assertEquals(7, selectedId)
        assertEquals(2, selectedPageSize)
    }

    @Test
    fun chat_history_screen_clicking_new_chat_fab_invokes_onChatSelected_with_null() {
        var selectedId: Int? = -1
        var selectedPageSize: Int? = -1
        val viewModel = createViewModel(
            onChatSelected = { id, pageSize ->
                selectedId = id
                selectedPageSize = pageSize
            },
        )

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryScreen(
                    viewModel = viewModel,
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ChatHistoryTestTags.NEW_CHAT_FAB).performClick()

        assertEquals(null, selectedId)
        assertEquals(0, selectedPageSize)
    }

    @Test
    fun chat_history_screen_clicking_back_button_triggers_onBack() {
        var backClicked = false
        val viewModel = createViewModel()

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryScreen(
                    viewModel = viewModel,
                    onBack = { backClicked = true },
                )
            }
        }

        composeTestRule.onNodeWithTag(AppScreenTestTags.BACK_BUTTON).performClick()

        assertTrue(backClicked)
    }

    @Test
    fun chat_history_screen_displays_error_dialog_when_repository_fails() {
        val viewModel = createViewModel(repository = FailingChatRepository())

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryScreen(
                    viewModel = viewModel,
                    onBack = {},
                )
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodesWithTag(AppErrorDialogTestTags.CRITICAL_DIALOG)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.onNodeWithTag(AppErrorDialogTestTags.CRITICAL_DIALOG).assertIsDisplayed()
        composeTestRule.onNodeWithText("Repository failure").assertIsDisplayed()
    }
}

private class FailingChatRepository(
    private val delegate: FakeChatRepository = FakeChatRepository(),
) : ChatRepository by delegate {
    override fun getChatsPagedFlow(page: Int, pageSize: Int): Flow<List<Chat>> = flow {
        throw IllegalStateException("Repository failure")
    }
}
