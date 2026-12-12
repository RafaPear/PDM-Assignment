package pt.isel.pdm.app.ui.screens.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.PreviewParameter
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.appScaffold.AppScreen
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.spacing
import pt.isel.pdm.app.ui.utils.LoadingPage

object SettingsScreenTestTags {
    const val API_KEY_INPUT = "settings_api_key_input"
    const val SAVE_BUTTON = "settings_save_button"
    const val LOAD_ERROR_BACK_BUTTON = "settings_load_error_back_button"
    const val SAVE_ERROR_DIALOG = "settings_save_error_dialog"
    const val SAVE_ERROR_DISMISS_BUTTON = "settings_save_error_dismiss_button"
}

object SettingsScreenColors {
    @Composable
    fun loadErrorText() = MaterialTheme.colorScheme.error

    @Composable
    fun sectionTitle() = MaterialTheme.colorScheme.primary

    @Composable
    fun supportingText() = MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
fun SettingsScreen(
    state: SettingsScreenState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onApiKeyChange: (String) -> Unit = {},
    onSave: () -> Unit = {},
    onSaveErrorDismiss: () -> Unit = {},
    onSaveConfirmationShow: () -> Unit = {},
) {
    BackHandler(enabled = !state.isBackEnabled) { }

    val snackBarHostState = remember { SnackbarHostState() }
    val savedMessage = stringResource(R.string.api_key_saved)
    val currentOnSaveConfirmationShow by rememberUpdatedState(onSaveConfirmationShow)

    LaunchedEffect(state) {
        if (state is SettingsScreenState.Original && state.showSaveConfirmation) {
            snackBarHostState.showSnackbar(savedMessage)
            currentOnSaveConfirmationShow()
        }
    }

    AppScreen(
        title = stringResource(R.string.settings),
        modifier = modifier,
        onBack = onBack,
        snackBarHost = { SnackbarHost(hostState = snackBarHostState) },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .imePadding()
            .padding(horizontal = MaterialTheme.spacing.large)

        when (state) {
            is SettingsScreenState.Loading -> {
                LoadingPage(description = stringResource(R.string.saving))
            }

            is SettingsScreenState.LoadError -> {
                LoadErrorContent(onBack = onBack, modifier = contentModifier)
            }

            is SettingsScreenState.WithValue -> {
                SettingsForm(
                    state = state,
                    onApiKeyChange = onApiKeyChange,
                    onSave = onSave,
                    modifier = contentModifier,
                )

                if (state is SettingsScreenState.SaveError) {
                    AlertDialog(
                        modifier = Modifier.testTag(SettingsScreenTestTags.SAVE_ERROR_DIALOG),
                        onDismissRequest = onSaveErrorDismiss,
                        text = { Text(stringResource(R.string.settings_save_error)) },
                        confirmButton = {
                            TextButton(
                                onClick = onSaveErrorDismiss,
                                modifier = Modifier.testTag(SettingsScreenTestTags.SAVE_ERROR_DISMISS_BUTTON),
                            ) {
                                Text(stringResource(R.string.dismiss))
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadErrorContent(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.settings_load_error),
            style = MaterialTheme.typography.bodyLarge,
            color = SettingsScreenColors.loadErrorText(),
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

        Button(
            onClick = onBack,
            modifier = Modifier.testTag(SettingsScreenTestTags.LOAD_ERROR_BACK_BUTTON),
        ) {
            Text(stringResource(R.string.back))
        }
    }
}

@Composable
private fun SettingsForm(
    state: SettingsScreenState.WithValue,
    onApiKeyChange: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showValidationError = state.isValidationFeedbackVisible && !state.isApiKeyValid

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.gemini_api_configuration),
            style = MaterialTheme.typography.titleMedium,
            color = SettingsScreenColors.sectionTitle(),
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

        OutlinedTextField(
            value = state.apiKey,
            onValueChange = onApiKeyChange,
            label = { Text(stringResource(R.string.api_key)) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(SettingsScreenTestTags.API_KEY_INPUT),
            singleLine = true,
            enabled = state.isInputEnabled,
            isError = showValidationError,
            supportingText = if (showValidationError) {
                { Text(stringResource(R.string.api_key_error_blank)) }
            } else {
                null
            },
            visualTransformation = PasswordVisualTransformation(),
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

        Text(
            text = stringResource(R.string.api_key_storage_info),
            style = MaterialTheme.typography.bodySmall,
            color = SettingsScreenColors.supportingText(),
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraLarge))

        Button(
            onClick = onSave,
            enabled = state.isSaveEnabled,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .testTag(SettingsScreenTestTags.SAVE_BUTTON),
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

@Suppress("UnusedPrivateMember")
@ThemePreviews
@Composable
private fun SettingsScreenPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        SettingsScreen(
            state = SettingsScreenState.Original(),
            onBack = {},
        )
    }
}
