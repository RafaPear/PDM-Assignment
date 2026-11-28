package pt.isel.pdm.ui.screens.activeChat

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatTestTags
import pt.isel.pdm.app.ui.screens.activechat.utils.MessageBubble
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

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
                    )
                    MessageBubble(
                        text = "Assistant response",
                        isUser = false,
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag(ActiveChatTestTags.USER_MESSAGE)
            .assertIsDisplayed()
            .assertTextContains("User question")
        composeTestRule.onNodeWithTag(ActiveChatTestTags.ASSISTANT_MESSAGE)
            .assertIsDisplayed()
            .assertTextContains("Assistant response")
    }
}
