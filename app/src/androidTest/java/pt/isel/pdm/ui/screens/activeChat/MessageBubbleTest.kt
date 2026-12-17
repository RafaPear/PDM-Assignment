package pt.isel.pdm.ui.screens.activeChat

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.screens.activechat.utils.LoadingMessageBubble
import pt.isel.pdm.app.ui.screens.activechat.utils.MessageBubble
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import java.util.concurrent.atomic.AtomicBoolean

@RunWith(AndroidJUnit4::class)
class MessageBubbleTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun message_bubble_displays_user_and_assistant_messages() {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                Column {
                    MessageBubble(
                        text = "User question",
                        isUser = true,
                        onAnimationComplete = {},
                    )

                    MessageBubble(
                        text = "Assistant response",
                        isUser = false,
                        onAnimationComplete = {},
                    )
                }
            }
        }

        composeTestRule
            .onNodeWithText("User question")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Assistant response")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun user_message_is_aligned_to_the_right_and_assistant_to_the_left() {
        val message = "Test message"

        composeTestRule.setContent {
            PDMAssignmentTheme {
                Column {
                    MessageBubble(
                        text = message,
                        isUser = true,
                        onAnimationComplete = {},
                    )

                    MessageBubble(
                        text = message,
                        isUser = false,
                        onAnimationComplete = {},
                    )
                }
            }
        }

        val userBounds = composeTestRule
            .onAllNodesWithText(message)[0]
            .fetchSemanticsNode()
            .boundsInRoot

        val assistantBounds = composeTestRule
            .onAllNodesWithText(message)[1]
            .fetchSemanticsNode()
            .boundsInRoot

        assertTrue(
            "User message should be positioned to the right of assistant message",
            userBounds.left > assistantBounds.left
        )
    }

    @Test
    fun animated_assistant_message_calls_onAnimationComplete() {
        val animationCompleted = AtomicBoolean(false)

        composeTestRule.setContent {
            PDMAssignmentTheme {
                MessageBubble(
                    text = "Hello",
                    isUser = false,
                    isAnimated = true,
                    onAnimationComplete = {
                        animationCompleted.set(true)
                    },
                )
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 3000) {
            animationCompleted.get()
        }

        assertTrue(animationCompleted.get())
    }

    @Test
    fun animated_assistant_message_reveals_text_gradually() {
        val response = "Hello"

        composeTestRule.setContent {
            PDMAssignmentTheme {
                MessageBubble(
                    text = response,
                    isUser = false,
                    isAnimated = true,
                    onAnimationComplete = {},
                )
            }
        }

        assertTrue(
            composeTestRule.onAllNodesWithText(response).fetchSemanticsNodes().isEmpty()
        )
        composeTestRule.waitUntil(timeoutMillis = 3000) {
            composeTestRule.onAllNodesWithText(response).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText(response).assertIsDisplayed()
    }

    @Test
    fun loading_message_bubbles_are_rendered() {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                Column {
                    LoadingMessageBubble(isUser = true)
                    LoadingMessageBubble(isUser = false)
                }
            }
        }

        composeTestRule.waitForIdle()

        val image = composeTestRule
            .onRoot()
            .captureToImage()

        assertTrue(image.width > 0)
        assertTrue(image.height > 0)
    }
}
