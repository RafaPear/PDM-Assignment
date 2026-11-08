package pt.isel.pdm.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import pt.isel.pdm.R
import pt.isel.pdm.app.AppScreen
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.spacing

@Composable
fun AboutScreen(onBack: () -> Unit) {
    AppScreen(title = stringResource(R.string.about), onBack = onBack) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(all = MaterialTheme.spacing.medium)
        ) {
            Text(
                text = stringResource(R.string.app_title),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

            Text(
                text = stringResource(R.string.about_assignment),
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

            Text(
                text = stringResource(R.string.authors),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.author_gustavo),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = stringResource(R.string.author_ian),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = stringResource(R.string.author_rafael),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@pt.isel.pdm.app.ui.theme.ThemePreviews
@Composable
fun AboutScreenPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        AboutScreen(onBack = {})
    }
}
