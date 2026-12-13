package pt.isel.pdm.ui.screens.activeChat

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.app.ui.appScaffold.AppScreenTestTags
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatScreen
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatTestTags
import pt.isel.pdm.app.ui.screens.activechat.CHAT_HISTORY_PAGE_SIZE
import pt.isel.pdm.app.ui.screens.drawer.AppDrawerTestTags
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

@RunWith(AndroidJUnit4::class)
class ActiveChatScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun active_chat_screen_starts_with_drawer_closed_and_opens_it_from_top_bar() {
        val viewModel = createTestViewModel()

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatScreen(
                    viewModel = viewModel,
                    onNavigateToChatHistory = {},
                    onSelectChat = {},
                    onNavigateToSettings = {},
                    onNavigateToAbout = {},
                    onNewChat = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(AppScreenTestTags.DRAWER_BUTTON).assertIsDisplayed()
        assertDrawerClosed()
        composeTestRule.onNodeWithTag(AppScreenTestTags.DRAWER_BUTTON).performClick()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.SETTINGS_ITEM).assertIsDisplayed()
    }

    @Test
    fun active_chat_screen_opens_drawer_with_edge_swipe_gesture() {
        val viewModel = createTestViewModel()

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatScreen(
                    viewModel = viewModel,
                    onNavigateToChatHistory = {},
                    onSelectChat = {},
                    onNavigateToSettings = {},
                    onNavigateToAbout = {},
                    onNewChat = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ActiveChatTestTags.SCREEN_CONTENT)
            .performTouchInput {
                swipeRight(
                    startX = 1f,
                    endX = width * 0.8f,
                )
            }

        composeTestRule.onNodeWithTag(AppDrawerTestTags.SETTINGS_ITEM).assertIsDisplayed()
    }

    @Test
    fun active_chat_screen_shows_only_first_chat_history_page() {
        val chats = (1..(CHAT_HISTORY_PAGE_SIZE + 3)).map { id ->
            createTestChat(id = id, title = "Chat $id", history = emptyList())
        }
        val viewModel = createTestViewModel(FakeChatRepository(initialChats = chats))

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatScreen(
                    viewModel = viewModel,
                    onNavigateToChatHistory = {},
                    onSelectChat = {},
                    onNavigateToSettings = {},
                    onNavigateToAbout = {},
                    onNewChat = {},
                )
            }
        }

        openDrawer()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.RECENT_CHATS_LIST)
            .performScrollToNode(hasTestTag(AppDrawerTestTags.recentChat(CHAT_HISTORY_PAGE_SIZE)))
        composeTestRule.onNodeWithTag(
            AppDrawerTestTags.recentChat(CHAT_HISTORY_PAGE_SIZE),
        ).assertIsDisplayed()
        assertEquals(
            0,
            composeTestRule.onAllNodesWithTag(
                AppDrawerTestTags.recentChat(CHAT_HISTORY_PAGE_SIZE + 1),
            ).fetchSemanticsNodes().size,
        )
    }

    @Test
    fun active_chat_screen_navigates_to_settings_about_and_history_from_drawer() {
        var settingsNavigations = 0
        var aboutNavigations = 0
        var historyNavigations = 0
        val viewModel = createTestViewModel()

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatScreen(
                    viewModel = viewModel,
                    onNavigateToChatHistory = { historyNavigations++ },
                    onSelectChat = {},
                    onNavigateToSettings = { settingsNavigations++ },
                    onNavigateToAbout = { aboutNavigations++ },
                    onNewChat = {},
                )
            }
        }

        openDrawer()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.SETTINGS_ITEM).performClick()
        composeTestRule.waitForIdle()
        assertDrawerClosed()
        openDrawer()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.ABOUT_ITEM).performClick()
        composeTestRule.waitForIdle()
        assertDrawerClosed()
        openDrawer()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.CHAT_HISTORY_ITEM).performClick()
        composeTestRule.waitForIdle()
        assertDrawerClosed()

        assertEquals(1, settingsNavigations)
        assertEquals(1, aboutNavigations)
        assertEquals(1, historyNavigations)
    }

    @Test
    fun active_chat_screen_selects_recent_chat_from_drawer_and_passes_chat_id() {
        val recentChat = createTestChat(id = 7, title = "Recent chat")
        val repository = FakeChatRepository(initialChats = listOf(recentChat))
        val viewModel = createTestViewModel(repository)
        var selectedChatId: Int? = null

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatScreen(
                    viewModel = viewModel,
                    onNavigateToChatHistory = {},
                    onSelectChat = { selectedChatId = it },
                    onNavigateToSettings = {},
                    onNavigateToAbout = {},
                    onNewChat = {},
                )
            }
        }

        openDrawer()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.recentChat(7)).performClick()
        composeTestRule.waitForIdle()

        assertEquals(7, selectedChatId)
        assertDrawerClosed()
    }

    @Test
    fun active_chat_screen_triggers_new_chat_action_when_top_bar_button_clicked() {
        var newChatActions = 0
        val viewModel = createTestViewModel()

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatScreen(
                    viewModel = viewModel,
                    onNavigateToChatHistory = {},
                    onSelectChat = {},
                    onNavigateToSettings = {},
                    onNavigateToAbout = {},
                    onNewChat = { newChatActions++ },
                )
            }
        }

        composeTestRule.onNodeWithTag(ActiveChatTestTags.NEW_CHAT_BUTTON).performClick()

        assertEquals(1, newChatActions)
    }

    @Test
    fun active_chat_screen_triggers_new_chat_action_when_drawer_button_clicked() {
        var newChatActions = 0
        val viewModel = createTestViewModel()

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatScreen(
                    viewModel = viewModel,
                    onNavigateToChatHistory = {},
                    onSelectChat = {},
                    onNavigateToSettings = {},
                    onNavigateToAbout = {},
                    onNewChat = { newChatActions++ },
                )
            }
        }

        openDrawer()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.NEW_CHAT_BUTTON).performClick()
        composeTestRule.waitForIdle()

        assertEquals(1, newChatActions)
        assertDrawerClosed()
    }

    @Test
    fun active_chat_screen_sending_message_displays_user_message_and_assistant_response() {
        val viewModel = createTestViewModel()

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatScreen(
                    viewModel = viewModel,
                    onNavigateToChatHistory = {},
                    onSelectChat = {},
                    onNavigateToSettings = {},
                    onNavigateToAbout = {},
                    onNewChat = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ActiveChatTestTags.MESSAGE_INPUT)
            .performTextInput("What is Compose?")
        composeTestRule.onNodeWithTag(ActiveChatTestTags.SEND_BUTTON)
            .performClick()
        composeTestRule.onNodeWithText("What is Compose?")
            .assertIsDisplayed()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodesWithTag(ActiveChatTestTags.SEND_BUTTON)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.onNodeWithTag(ActiveChatTestTags.assistantMessage(0)).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ActiveChatTestTags.SEND_BUTTON).assertIsDisplayed()
    }

    private fun openDrawer() {
        composeTestRule.onNodeWithTag(AppScreenTestTags.DRAWER_BUTTON).performClick()
        composeTestRule.waitForIdle()
    }

    private fun assertDrawerClosed() {
        composeTestRule.onNodeWithTag(AppDrawerTestTags.SETTINGS_ITEM).assertIsNotDisplayed()
    }
}
