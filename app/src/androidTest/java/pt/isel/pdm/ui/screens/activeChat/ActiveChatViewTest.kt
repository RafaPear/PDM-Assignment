package pt.isel.pdm.ui.screens.activeChat

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatTestTags
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatUiState
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatView
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.core.Message.MessageUser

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
                    onCancel = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(ActiveChatTestTags.SEND_BUTTON)
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(ActiveChatTestTags.MESSAGE_INPUT)
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(ActiveChatTestTags.USER_MESSAGE)
            .assertIsDisplayed()
            .assertTextContains("How does Compose work?")
        composeTestRule.onNodeWithTag(ActiveChatTestTags.ASSISTANT_MESSAGE)
            .assertIsDisplayed()
            .assertTextContains("It renders UI from state.")
    }

    fun active_chat_view_can_input_messages_and_triggers_callback() {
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
                    onCancel = {},
                )
            }
        }

        val textInputNode = composeTestRule.onNodeWithTag(ActiveChatTestTags.MESSAGE_INPUT)

        textInputNode.performTextInput(textInput)
        textInputNode.assertTextContains(textInput)
        textInputNode.ass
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
    fun active_chat_view_displays_cancel_button_and_triggers_callback_when_waiting_response() {
        var cancelled = false
        val chat = createTestChat(
            history = listOf("Question"),
        )

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ActiveChatView(
                    state = ActiveChatUiState.WaitingResponse(
                        messageSent = chat.last() as MessageUser,
                    ),
                    chat = chat,
                    onOpenDrawer = {},
                    onSendMessage = {},
                    onCancel = { cancelled = true },
                )
            }
        }

        composeTestRule.onNodeWithTag(ActiveChatTestTags.CANCEL_BUTTON)
            .assertIsDisplayed()
            .performClick()

        assertTrue(cancelled)
    }
}
