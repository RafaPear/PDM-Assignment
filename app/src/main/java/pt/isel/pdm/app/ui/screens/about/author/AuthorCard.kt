package pt.isel.pdm.app.ui.screens.about.author

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.spacing
import pt.isel.pdm.app.ui.utils.AsyncAvatarLoad

private const val CARD_AVATAR_WEIGHT = 0.2f
private const val CARD_CONTENT_WEIGHT = 0.8f
private val AVATAR_BORDER_WIDTH = 2.dp

object AuthorCardColors {
    @Composable
    fun cardBackground() = MaterialTheme.colorScheme.surfaceVariant

    @Composable
    fun cardContent() = MaterialTheme.colorScheme.onSurfaceVariant

    @Composable
    fun avatarBorder() = MaterialTheme.colorScheme.primary

    @Composable
    fun avatarBackground() = MaterialTheme.colorScheme.primaryContainer

    @Composable
    fun authorName() = MaterialTheme.colorScheme.onSurface

    @Composable
    fun authorDetails() = MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
fun AuthorCard(
    author: Author,
    modifier: Modifier = Modifier,
    withAvatar: Boolean = true,
) {
    val authorName = stringResource(author.nameRes)
    val authorNumber = stringResource(author.numberRes)
    val githubUsername = stringResource(author.githubUsernameRes)
    val avatarUrl = getAvatarUrl(githubUsername)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = AuthorCardColors.cardBackground(),
            contentColor = AuthorCardColors.cardContent(),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            AsyncAvatarLoad(
                modifier = Modifier
                    .weight(CARD_AVATAR_WEIGHT)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .border(
                        width = AVATAR_BORDER_WIDTH,
                        color = AuthorCardColors.avatarBorder(),
                        shape = CircleShape,
                    )
                    .background(AuthorCardColors.avatarBackground()),
                data = if (!withAvatar) null else avatarUrl,
                description = R.string.author_avatar_description,
            )

            Column(modifier = Modifier.weight(CARD_CONTENT_WEIGHT)) {
                Text(
                    text = authorName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AuthorCardColors.authorName(),
                )
                Text(
                    text = "$authorNumber • @$githubUsername",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AuthorCardColors.authorDetails(),
                )
            }
        }
    }
}

@Preview
@ThemePreviews
@Composable
private fun AuthorCardPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        AuthorCard(
            author = Author.DEFAULT_AUTHORS.first(),
            modifier = Modifier.padding(MaterialTheme.spacing.medium),
        )
    }
}

@Preview
@ThemePreviews
@Composable
private fun AuthorCardPreviewWithIcon(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        AuthorCard(
            author = Author.DEFAULT_AUTHORS.first(),
            modifier = Modifier.padding(MaterialTheme.spacing.medium),
            withAvatar = false,
        )
    }
}
