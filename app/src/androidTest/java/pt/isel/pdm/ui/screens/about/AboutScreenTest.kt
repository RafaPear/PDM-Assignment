package pt.isel.pdm.ui.screens.about

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.appScaffold.AppScreenTestTags
import pt.isel.pdm.app.ui.screens.about.AboutScreen
import pt.isel.pdm.app.ui.screens.about.author.Author
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

@RunWith(AndroidJUnit4::class)
class AboutScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun about_screen_renders_title_description_and_authors() {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                AboutScreen(onBack = {}, withAvatar = false)
            }
        }

        composeTestRule.onNodeWithTag(AppScreenTestTags.TOP_BAR_TITLE).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.about)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.app_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.about_assignment)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.authors)).assertIsDisplayed()

        Author.DEFAULT_AUTHORS.forEach { author ->
            val name = context.getString(author.nameRes)
            val number = context.getString(author.numberRes)
            val github = context.getString(author.githubUsernameRes)

            composeTestRule.onNodeWithText(name).assertIsDisplayed()
            composeTestRule.onNodeWithText("$number • @$github").assertIsDisplayed()
        }
    }

    @Test
    fun clicking_back_button_triggers_onBack() {
        var backClicked = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                AboutScreen(onBack = { backClicked = true }, withAvatar = false)
            }
        }

        composeTestRule.onNodeWithTag(AppScreenTestTags.BACK_BUTTON).performClick()

        assertTrue(backClicked)
    }
}
