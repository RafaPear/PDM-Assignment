package pt.isel.pdm.app.ui.screens.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.appScaffold.AppScreen
import pt.isel.pdm.app.ui.screens.about.author.Author
import pt.isel.pdm.app.ui.screens.about.author.AuthorCard
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.spacing

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    authors: List<Author> = Author.DEFAULT_AUTHORS,
    withAvatar: Boolean = true,
) {
    AppScreen(
        title = stringResource(R.string.about),
        modifier = modifier,
        onBack = onBack,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            item {
                Text(
                    text = stringResource(R.string.app_title),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            item {
                Text(
                    text = stringResource(R.string.about_assignment),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            item {
                Text(
                    text = stringResource(R.string.authors),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            items(authors, key = { it.githubUsernameRes }) { author ->
                AuthorCard(author = author, withAvatar = withAvatar)
            }
        }
    }
}

@Preview
@ThemePreviews
@Composable
private fun AboutScreenPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        AboutScreen(onBack = {})
    }
}

@Preview
@ThemePreviews
@Composable
private fun AboutScreenPreviewWithIcon(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        AboutScreen(onBack = {}, withAvatar = false)
    }
}
