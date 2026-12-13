package pt.isel.pdm.ui.screens.chatHistory

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.R
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryScreen
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

@RunWith(AndroidJUnit4::class)
class ChatHistoryScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun chat_history_screen_selects_chat_and_calls_back_and_new_chat_actions() {
        val chat = createHistoryTestChat(
            id = 12,
            title = "Selected chat",
            history = listOf("Question", "Answer", "Another question"),
        )
        var selectedChatId: Int? = null
        var selectedPageSize = 0
        var backCalls = 0
        var newChatCalls = 0
        val viewModel = createHistoryTestViewModel(
            repository = FakeChatRepository(initialChats = listOf(chat)),
            onChatSelected = { id, pageSize ->
                selectedChatId = id
                selectedPageSize = pageSize
                if (id == null) newChatCalls++
            },
        )

        composeTestRule.setContent {
            PDMAssignmentTheme {
                ChatHistoryScreen(
                    viewModel = viewModel,
                    onBack = { backCalls++ },
                )
            }
        }

        composeTestRule.onNodeWithText("Selected chat").assertIsDisplayed().performClick()
        assertEquals(12, selectedChatId)
        assertEquals(3, selectedPageSize)

        composeTestRule.onNodeWithContentDescription(
            contextString(R.string.cancel),
        ).performClick()
        composeTestRule.waitForIdle()
        assertEquals(
            0,
            composeTestRule.onAllNodesWithText("Selected chat").fetchSemanticsNodes().size,
        )

        composeTestRule.onNodeWithContentDescription(
            contextString(R.string.new_chat),
        ).performClick()
        assertEquals(1, newChatCalls)

        composeTestRule.onNodeWithContentDescription(
            contextString(R.string.back),
        ).performClick()
        assertEquals(1, backCalls)
    }

    private fun contextString(resourceId: Int): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(resourceId)
}
