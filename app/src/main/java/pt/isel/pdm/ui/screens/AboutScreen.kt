package pt.isel.pdm.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import pt.isel.pdm.ui.theme.DynamicColorProvider
import pt.isel.pdm.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.ui.theme.ThemePreviews

@Composable
fun AboutScreen() {

    Column {
        Text(
            text = "DroidMentor",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "About PDM Assignment",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Authors",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "- Gustavo Costa (52808)",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "- Ian Frunze (52867)",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "- Rafael Pereira (52880)",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@ThemePreviews
@Composable
fun AboutScreenPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        AboutScreen()
    }
}
