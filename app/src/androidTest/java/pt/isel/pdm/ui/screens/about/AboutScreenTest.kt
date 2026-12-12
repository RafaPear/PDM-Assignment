package pt.isel.pdm.ui.screens.about

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.screens.about.AboutScreen
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

@RunWith(AndroidJUnit4::class)
class AboutScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // TODO need review
    @Test
    fun about_screen_renders_app_title_and_authors_section() {
        composeTestRule.setContent {
            PDMAssignmentTheme {
                AboutScreen(onBack = {})
            }
        }

        composeTestRule.onNodeWithText("DroidMentor").assertIsDisplayed()
        composeTestRule.onNodeWithText("Authors", substring = true, ignoreCase = true)
            .assertIsDisplayed()
    }
}
