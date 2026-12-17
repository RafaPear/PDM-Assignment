package pt.isel.pdm.ui

import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Assert.assertTrue

fun ComposeTestRule.assertIsAbove(topTag: String, bottomTag: String) {
    val topBounds = this.onNodeWithTag(topTag, useUnmergedTree = true).getUnclippedBoundsInRoot()
    val bottomBounds = this.onNodeWithTag(bottomTag, useUnmergedTree = true).getUnclippedBoundsInRoot()

    assertTrue(
        "Top bounds should be above bottom bounds",
        topBounds.bottom <= bottomBounds.top
    )
}