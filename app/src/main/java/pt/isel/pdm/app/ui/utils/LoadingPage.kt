package pt.isel.pdm.app.ui.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatScreenPreview
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.spacing

private const val SCRIM_ALPHA = 0.7f

object LoadingPageTestTags {
    const val CONTAINER = "loading_page_container"
    const val INDICATOR = "loading_page_indicator"
    const val TEXT = "loading_page_text"
}

@Composable
fun LoadingPage(
    description: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag(LoadingPageTestTags.CONTAINER)
            .clickable(enabled = true, onClick = { /* Do nothing */ })
            .background(color = MaterialTheme.colorScheme.scrim.copy(alpha = SCRIM_ALPHA)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            MaterialTheme.spacing.medium,
            Alignment.CenterVertically,
        ),
    ) {
        CircularProgressIndicator(
            modifier = Modifier.testTag(LoadingPageTestTags.INDICATOR),
            color = Color.White,
        )
        Text(
            modifier = Modifier.testTag(LoadingPageTestTags.TEXT),
            text = description,
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Suppress("UnusedPrivateMember")
@Composable
@ThemePreviews
@Preview
private fun LoadingPagePreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            LoadingPage(
                description = "Loading...",
            )
        }
    }
}

@Suppress("UnusedPrivateMember")
@Composable
@ThemePreviews
@Preview
private fun LoadingPageOnRealScreenPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ActiveChatScreenPreview(
            dynamicColor = dynamicColor,
        )

        LoadingPage(
            description = "Loading...",
        )
    }
}
