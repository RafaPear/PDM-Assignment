package pt.isel.pdm.app.ui.screens.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.PreviewParameter
import pt.isel.pdm.R
import pt.isel.pdm.app.AppScreen
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.spacing

@Composable
fun SettingsScreen(
    state: SettingsScreenState,
    onBack: () -> Unit,
    onApiKeyChange: (String) -> Unit = {},
    onSave: () -> Unit = {},
    onSaveErrorDismissed: () -> Unit = {},
    onSaveConfirmationShown: () -> Unit = {}
) {
    BackHandler(enabled = !state.isBackEnabled) { }

    val snackbarHostState = remember { SnackbarHostState() }
    val savedMessage = stringResource(R.string.api_key_saved)

    LaunchedEffect(state) {
        if (state is SettingsScreenState.Original && state.showSaveConfirmation) {
            snackbarHostState.showSnackbar(savedMessage)
            onSaveConfirmationShown()
        }
    }

    AppScreen(
        title = stringResource(R.string.settings),
        onBack = onBack,
        isBackEnabled = state.isBackEnabled,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = MaterialTheme.spacing.large)

        when (state) {
            is SettingsScreenState.Loading -> {
                Box(modifier = contentModifier, contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is SettingsScreenState.LoadError -> {
                LoadErrorContent(modifier = contentModifier, onBack = onBack)
            }

            is SettingsScreenState.WithValue -> {
                SettingsForm(
                    state = state,
                    modifier = contentModifier,
                    onApiKeyChange = onApiKeyChange,
                    onSave = onSave
                )

                if (state is SettingsScreenState.SaveError) {
                    AlertDialog(
                        onDismissRequest = onSaveErrorDismissed,
                        text = { Text(stringResource(R.string.settings_save_error)) },
                        confirmButton = {
                            TextButton(onClick = onSaveErrorDismissed) {
                                Text(stringResource(R.string.dismiss))
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadErrorContent(
    modifier: Modifier,
    onBack: () -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.settings_load_error),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

        Button(onClick = onBack) {
            Text(stringResource(R.string.back))
        }
    }
}

@Composable
private fun SettingsForm(
    state: SettingsScreenState.WithValue,
    modifier: Modifier,
    onApiKeyChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val showValidationError = state.isValidationFeedbackVisible && !state.isApiKeyValid

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.gemini_api_configuration),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

        OutlinedTextField(
            value = state.apiKey,
            onValueChange = onApiKeyChange,
            label = { Text(stringResource(R.string.api_key)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = state.isInputEnabled,
            isError = showValidationError,
            supportingText = if (showValidationError) {
                { Text(stringResource(R.string.api_key_error_blank)) }
            } else {
                null
            },
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

        Text(
            text = stringResource(R.string.api_key_storage_info),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraLarge))

        Button(
            onClick = onSave,
            enabled = state.isSaveEnabled,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            val buttonLabel = if (state is SettingsScreenState.Saving) {
                R.string.saving
            } else {
                R.string.save
            }
            Text(stringResource(buttonLabel))
        }
    }
}

@ThemePreviews
@Composable
fun SettingsScreenPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        SettingsScreen(
            state = SettingsScreenState.Original(),
            onBack = {}
        )
    }
}