package pt.isel.pdm.ui.screens.activeChat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.appScaffold.AppErrorDialogTestTags
import pt.isel.pdm.app.ui.appScaffold.AppScreenTestTags
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatTestTags
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatView
import pt.isel.pdm.app.ui.screens.activechat.viewModel.ActiveChatUiState
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message.MessageUser
import pt.isel.pdm.ui.assertIsAbove
import pt.isel.pdm.utils.Either

@RunWith(AndroidJUnit4::class)
class ActiveChatViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    /* IDLE */
    @Test
    fun active_chat_view_displays_correctly() {
        val chat = createTestChat(
            title = "Compose questions",
            history = listOf("How does Compose work?", "It renders UI from state."),
        )

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatView(
                    state = ActiveChatUiState.Idle,
                    chat = chat,
                    onOpenDrawer = {},
                    onSendMessage = {},
                    editMessage = { _, _ -> },
                    deleteMessage = {},
                    onCancel = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ActiveChatTestTags.SEND_BUTTON)
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(ActiveChatTestTags.MESSAGE_INPUT)
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(ActiveChatTestTags.userMessage(1), useUnmergedTree = true)
            .assertExists()
            .assertTextContains("How does Compose work?")
        composeTestRule.onNodeWithTag(ActiveChatTestTags.assistantMessage(0), useUnmergedTree = true)
            .assertExists()
            .assertTextContains("It renders UI from state.")
    }

    @Test
    fun active_chat_view_displays_messages_in_correct_order() {
        val messages = List(10) {
            "message: $it"
        }

        val chat = createTestChat(
            history = messages
        )

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatView(
                    state = ActiveChatUiState.Idle,
                    chat = chat,
                    onOpenDrawer = {},
                    onSendMessage = {},
                    editMessage = { _, _ -> },
                    deleteMessage = {},
                    onCancel = {},
                )
            }
        }

        // The latest message in the chat should appear at the bottom of the screen.
        val messagesReversed = messages.reversed()
        var idx = 0

        while (messagesReversed.size > idx) {
            composeTestRule.assertIsAbove(
                topTag = ActiveChatTestTags.userMessage(idx + 1),
                bottomTag = ActiveChatTestTags.assistantMessage(idx)
            )
            idx += 2
        }
    }

    @Test
    fun active_chat_view_can_input_messages() {
        val chat = createTestChat(
            history = listOf("Existing message", "Existing reply"),
        )

        val textInput = "New message"

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatView(
                    state = ActiveChatUiState.Idle,
                    chat = chat,
                    skeletonCount = 3,
                    onOpenDrawer = {},
                    onSendMessage = {},
                    editMessage = { _, _ -> },
                    deleteMessage = {},
                    onCancel = {},
                )
            }
        }

        val textInputNode = composeTestRule.onNodeWithTag(ActiveChatTestTags.MESSAGE_INPUT)

        textInputNode.performTextInput(textInput)
        textInputNode.assertTextContains(textInput)
    }

    @Test
    fun active_chat_view_can_scroll_messages() {
        val lstMessage = List(20) { "Message $it" }
        val chat = createTestChat(
            history = lstMessage,
        )

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatView(
                    state = ActiveChatUiState.Idle,
                    chat = chat,
                    onOpenDrawer = {},
                    onSendMessage = {},
                    editMessage = { _, _ -> },
                    deleteMessage = {},
                    onCancel = {},
                )
            }
        }

        val firstMessageTag = ActiveChatTestTags.assistantMessage(0)
        val lastMessageTag = ActiveChatTestTags.userMessage(lstMessage.size - 1)

        composeTestRule.onNodeWithTag(firstMessageTag)
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(lastMessageTag).assertIsNotDisplayed()

        composeTestRule.onNodeWithTag(ActiveChatTestTags.MESSAGE_LIST)
            .performScrollToNode(hasText("Message 0"))

        composeTestRule.onNodeWithTag(lastMessageTag, useUnmergedTree = true)
            .assertExists()

    }

    /* Error */
    @Test
    fun active_chat_view_displays_error_state() {
        val chat = createTestChat(
            history = listOf("Existing message", "Existing reply"),
        )

        var severity by mutableStateOf(Severity.CRITICAL)

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatView(
                    state = ActiveChatUiState.Error(
                        message = "An error occurred",
                        severity = severity
                    ),
                    chat = chat,
                    onOpenDrawer = {},
                    onSendMessage = {},
                    editMessage = { _, _ -> },
                    deleteMessage = {},
                    onCancel = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(AppErrorDialogTestTags.CRITICAL_DIALOG)
            .assertIsDisplayed()

        severity = Severity.WARNING
        composeTestRule.onNodeWithTag(AppErrorDialogTestTags.WARNING_DIALOG)
            .assertIsDisplayed()

        severity = Severity.INFO
        composeTestRule.onNodeWithTag(AppErrorDialogTestTags.INFO_DIALOG)
            .assertIsDisplayed()
    }

    /* Loading */
    @Test
    fun active_chat_view_disables_message_input_when_state_is_loading() {
        val chat = createTestChat(
            history = listOf("Existing message", "Existing reply"),
        )

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatView(
                    state = ActiveChatUiState.Loading(chatId = chat.id),
                    chat = chat,
                    skeletonCount = 3,
                    onOpenDrawer = {},
                    onSendMessage = {},
                    editMessage = { _, _ -> },
                    deleteMessage = {},
                    onCancel = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ActiveChatTestTags.MESSAGE_INPUT)
            .assertIsNotEnabled()
        composeTestRule.onNodeWithTag(ActiveChatTestTags.SEND_BUTTON)
            .assertIsNotEnabled()
    }

    @Test
    fun active_char_view_displays_loading_messages_when_state_is_loading() {
        val skeletonCount by mutableStateOf(4)
        val chat = createTestChat(
            history = listOf("Question"),
        )

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatView(
                    state = ActiveChatUiState.Loading(chatId = chat.id),
                    chat = chat,
                    skeletonCount = skeletonCount,
                    onOpenDrawer = {},
                    onSendMessage = {},
                    editMessage = { _, _ -> },
                    deleteMessage = {},
                    onCancel = {},
                )
            }
        }

        repeat(skeletonCount) { index ->
            composeTestRule.onNodeWithTag(ActiveChatTestTags.loadingMessage(index))
                .assertIsDisplayed()
        }
    }

    /* Waiting */
    @Test
    fun active_chat_view_disables_message_input_when_waiting_response() {
        val chat = createTestChat(
            history = listOf("Question"),
        )

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatView(
                    state = ActiveChatUiState.WaitingResponse(
                        userMessage = chat.last() as MessageUser,
                    ),
                    chat = chat,
                    onOpenDrawer = {},
                    onSendMessage = {},
                    editMessage = { _, _ -> },
                    deleteMessage = {},
                    onCancel = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ActiveChatTestTags.MESSAGE_INPUT)
            .assertIsNotEnabled()
    }

    @Test
    fun active_chat_view_displays_cancel_button_and_triggers_callback_when_waiting_response() {
        var cancelled = false
        val chat = createTestChat(
            history = listOf("Question"),
        )

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatView(
                    state = ActiveChatUiState.WaitingResponse(
                        userMessage = chat.last() as MessageUser,
                    ),
                    chat = chat,
                    onOpenDrawer = {},
                    onSendMessage = {},
                    editMessage = { _, _ -> },
                    deleteMessage = {},
                    onCancel = { cancelled = true },
                )
            }
        }

        composeTestRule.onNodeWithTag(ActiveChatTestTags.CANCEL_BUTTON)
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitForIdle()
        assertTrue(cancelled)
    }

    /* Displaying Response */
    @Test
    fun active_chat_view_animates_last_assistant_message_when_displaying_response() {
        val fullResponse = Either.Success("This is a long animated assistant response message.")
        val chat = createTestChat(
            history = listOf(
                "Earlier question",
                "Earlier answer",
                "Follow-up question",
                fullResponse.value,
            ),
        )

        composeTestRule.mainClock.autoAdvance = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatView(
                    state = ActiveChatUiState.DisplayingResponse(
                        response = fullResponse.value,
                        userMessage = MessageUser("Follow-up question", chat.id),
                        isDone = true,
                    ),
                    chat = chat,
                    onOpenDrawer = {},
                    onSendMessage = {},
                    editMessage = { _, _ -> },
                    deleteMessage = {},
                    onCancel = {},
                )
            }
        }

        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.mainClock.advanceTimeBy(50L)

        val assistantMessageNode =
            composeTestRule.onNodeWithTag(ActiveChatTestTags.STREAMING_RESPONSE)
        assistantMessageNode.assertIsDisplayed()

        composeTestRule.mainClock.advanceTimeBy(100L)

        val currentText = assistantMessageNode
            .fetchSemanticsNode()
            .config[SemanticsProperties.Text]
            .firstOrNull()?.text ?: ""
        assertTrue(
            "Expected partial text, but got length ${currentText.length}",
            currentText.length < fullResponse.value.length
        )

        composeTestRule.mainClock.autoAdvance = true
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            assistantMessageNode.fetchSemanticsNode()
                .config[SemanticsProperties.Text]
                .firstOrNull()?.text == fullResponse.value
        }

        composeTestRule.waitForIdle()

        assistantMessageNode.assertTextEquals(fullResponse.value)
        assertEquals(
            "The completed response should appear only in the animated bubble",
            1,
            composeTestRule.onAllNodesWithText(fullResponse.value).fetchSemanticsNodes().size,
        )
    }

    @Test
    fun active_chat_view_displays_empty_chat_ready_for_input() {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatView(
                    state = ActiveChatUiState.Idle,
                    chat = Chat.emptyChat(),
                    onOpenDrawer = {},
                    onSendMessage = {},
                    editMessage = { _, _ -> },
                    deleteMessage = {},
                    onCancel = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ActiveChatTestTags.MESSAGE_LIST).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ActiveChatTestTags.MESSAGE_INPUT).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ActiveChatTestTags.userMessage(0)).assertDoesNotExist()
        composeTestRule.onNodeWithTag(ActiveChatTestTags.assistantMessage(0)).assertDoesNotExist()
    }

    @Test
    fun active_chat_view_sends_message_and_triggers_top_bar_callbacks() {
        var sentMessage: String? = null
        var drawerOpened = false
        var newChatClicked = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatView(
                    state = ActiveChatUiState.Idle,
                    chat = Chat.emptyChat(),
                    onOpenDrawer = { drawerOpened = true },
                    onNewChat = { newChatClicked = true },
                    onSendMessage = { sentMessage = it },
                    editMessage = { _, _ -> },
                    deleteMessage = {},
                    onCancel = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(AppScreenTestTags.DRAWER_BUTTON).performClick()
        composeTestRule.onNodeWithTag(ActiveChatTestTags.NEW_CHAT_BUTTON).performClick()
        composeTestRule.onNodeWithTag(ActiveChatTestTags.MESSAGE_INPUT)
            .performTextInput("Hello Compose")
        composeTestRule.onNodeWithTag(ActiveChatTestTags.SEND_BUTTON).performClick()

        assertTrue(drawerOpened)
        assertTrue(newChatClicked)
        assertEquals("Hello Compose", sentMessage)
    }
}
