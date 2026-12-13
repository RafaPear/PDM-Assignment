package pt.isel.pdm.ui.utils

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.utils.LoadingPage
import pt.isel.pdm.app.ui.utils.LoadingPageTestTags

@RunWith(AndroidJUnit4::class)
class LoadingPageTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loading_page_displays_container_indicator_and_description() {
        val testDescription = "Carregando dados..."

        composeTestRule.setContent {
            PDMAssignmentTheme {
                LoadingPage(
                    description = testDescription
                )
            }
        }

        composeTestRule.onNodeWithTag(LoadingPageTestTags.CONTAINER).assertIsDisplayed()
        composeTestRule.onNodeWithTag(LoadingPageTestTags.INDICATOR).assertIsDisplayed()
        composeTestRule.onNodeWithTag(LoadingPageTestTags.TEXT, useUnmergedTree = true)
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(testDescription).assertIsDisplayed()
    }

    @Test
    fun loading_page_blocks_click_events_to_underlying_views() {
        val testDescription = "Carregando dados..."
        val tagButton = "Button"
        var buttonClicked = false

        composeTestRule.setContent {
            PDMAssignmentTheme {
                Button(
                    onClick = { buttonClicked = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(tagButton)
                ) {}
                LoadingPage(
                    description = testDescription
                )
            }
        }

        composeTestRule.onNodeWithTag(LoadingPageTestTags.CONTAINER).performClick()
        assertFalse(
            "Button should not be clickable when LoadingPage is displayed.",
            buttonClicked
        )
    }
}
