package pt.isel.pdm.ui.screens.activeChat

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.appScaffold.AppScreenTestTags
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatTestTags
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatUiState
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatView
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.core.Message.MessageUser

@RunWith(AndroidJUnit4::class)
class ActiveChatViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun active_chat_view_displays_chat_title_and_message_history() {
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

        composeTestRule.onNodeWithTag(AppScreenTestTags.TOP_BAR_TITLE)
            .assertIsDisplayed()
            .assertTextContains("Compose questions")
        composeTestRule.onNodeWithTag(ActiveChatTestTags.USER_MESSAGE)
            .assertIsDisplayed()
            .assertTextContains("How does Compose work?")
        composeTestRule.onNodeWithTag(ActiveChatTestTags.ASSISTANT_MESSAGE)
            .assertIsDisplayed()
            .assertTextContains("It renders UI from state.")
    }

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

        composeTestRule.onNodeWithTag(ActiveChatTestTags.MESSAGE_INPUT).assertIsNotEnabled()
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
