package pt.isel.pdm.ui.screens.drawer

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.screens.drawer.AppDrawerContent
import pt.isel.pdm.app.ui.screens.drawer.AppDrawerTestTags
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

@RunWith(AndroidJUnit4::class)
class AppDrawerContentTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // TODO need review
    @Test
    fun app_drawer_renders_navigation_items() {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                AppDrawerContent(
                    chats = emptyList(),
                    activeChatId = null,
                    onSelectChat = {},
                    onNewChat = {},
                    onNavigateToChatHistory = {},
                    onNavigateToSettings = {},
                    onNavigateToAbout = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(AppDrawerTestTags.NEW_CHAT_BUTTON).assertIsDisplayed()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.SETTINGS_ITEM).assertIsDisplayed()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.ABOUT_ITEM).assertIsDisplayed()
        composeTestRule.onNodeWithTag(AppDrawerTestTags.CHAT_HISTORY_ITEM).assertIsDisplayed()
    }

    // TODO need review
    @Test
    fun clicking_settings_item_triggers_onNavigateToSettings() {
        var settingsOpened = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                AppDrawerContent(
                    chats = emptyList(),
                    activeChatId = null,
                    onSelectChat = {},
                    onNewChat = {},
                    onNavigateToChatHistory = {},
                    onNavigateToSettings = { settingsOpened = true },
                    onNavigateToAbout = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(AppDrawerTestTags.SETTINGS_ITEM).performClick()

        assertTrue(settingsOpened)
    }

    // TODO need review
    @Test
    fun clicking_about_item_triggers_onNavigateToAbout() {
        var aboutOpened = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                AppDrawerContent(
                    chats = emptyList(),
                    activeChatId = null,
                    onSelectChat = {},
                    onNewChat = {},
                    onNavigateToChatHistory = {},
                    onNavigateToSettings = {},
                    onNavigateToAbout = { aboutOpened = true }
                )
            }
        }

        composeTestRule.onNodeWithTag(AppDrawerTestTags.ABOUT_ITEM).performClick()

        assertTrue(aboutOpened)
    }
}
