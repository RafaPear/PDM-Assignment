package pt.isel.pdm.ui.screens.activeChat

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatTestTags
import pt.isel.pdm.app.ui.screens.activechat.utils.ChatInputBar
import pt.isel.pdm.app.ui.screens.activechat.utils.ChatInputBarColors
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

@RunWith(AndroidJUnit4::class)
class ChatInputBarTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun chat_input_bar_sends_non_blank_message_and_clears_input_field() {
        var sentMessage: String? = null

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatInputBar(
                    onSendMessage = { sentMessage = it },
                    onCancel = {},
                    isSending = false,
                )
            }
        }

        val input = composeTestRule.onNodeWithTag(ActiveChatTestTags.MESSAGE_INPUT)
        val sendButton = composeTestRule.onNodeWithTag(ActiveChatTestTags.SEND_BUTTON)

        sendButton.assertIsNotEnabled()
        input.performTextInput("   ")
        sendButton.assertIsNotEnabled()
        input.performTextInput("Hello")
        sendButton.assertIsEnabled().performClick()

        assertEquals("   Hello", sentMessage)
        input.assertTextEquals("")
    }

    @Test
    fun send_button_color_changes_when_input_has_text() {
        var colorWithoutText: Color? = null
        var colorWithText: Color? = null

        composeTestRule.setContent {
            PDMAssignmentTheme {
                colorWithoutText = ChatInputBarColors.sendButton("")
                colorWithText = ChatInputBarColors.sendButton("message")
                ChatInputBar(
                    onSendMessage = {},
                    onCancel = {},
                    isSending = false,
                )
            }
        }

        assertNotEquals(colorWithoutText, colorWithText)
    }

    @Test
    fun chat_input_bar_displays_cancel_button_and_triggers_cancel_callback_when_sending() {
        var cancelled = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatInputBar(
                    onSendMessage = {},
                    onCancel = { cancelled = true },
                    isSending = true,
                )
            }
        }

        composeTestRule.onNodeWithTag(ActiveChatTestTags.CANCEL_BUTTON)
            .assertIsDisplayed()
            .performClick()

        assertTrue(cancelled)
    }

    @Test
    fun chat_input_bar_disables_text_input_when_enabled_is_false() {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatInputBar(
                    onSendMessage = {},
                    onCancel = {},
                    isSending = false,
                    enabled = false,
                )
            }
        }

        composeTestRule.onNodeWithTag(ActiveChatTestTags.MESSAGE_INPUT).assertIsNotEnabled()
    }
}
