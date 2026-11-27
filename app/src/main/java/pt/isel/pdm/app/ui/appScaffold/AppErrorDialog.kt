package pt.isel.pdm.app.ui.appScaffold

import android.app.Activity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.Severity

/**
 * Test tags used for identifying error dialogs in automated UI tests.
 */
object AppErrorDialogTestTags {
    const val INFO_DIALOG = "app_error_dialog_info"
    const val WARNING_DIALOG = "app_error_dialog_warning"
    const val CRITICAL_DIALOG = "app_error_dialog_critical"
}

/**
 * Displays an error dialog formatted according to the severity level of the provided [AppError].
 *
 * Handles different UI representations for [Severity.INFO], [Severity.WARNING], and [Severity.CRITICAL] errors.
 * Critical errors present a button that closes the application Activity when confirmed.
 *
 * @param error The [AppError] instance containing message and severity details.
 * @param onDismissError Callback triggered when non-critical dialogs are dismissed.
 */
@Composable
fun AppErrorDialog(
    error: AppError,
    modifier: Modifier = Modifier,
    onDismissError: (() -> Unit) = {},
) {
    val context = LocalContext.current

    when (error.severity) {
        Severity.INFO -> {
            ErrorAlert(
                modifier = modifier.testTag(AppErrorDialogTestTags.INFO_DIALOG),
                title = stringResource(R.string.info),
                message = error.message,
                icon = Icons.Default.Info,
                iconTint = MaterialTheme.colorScheme.primary,
                titleColor = MaterialTheme.colorScheme.primary,
                confirmButtonText = stringResource(R.string.ok),
                onConfirm = onDismissError,
            )
        }

        Severity.WARNING -> {
            ErrorAlert(
                modifier = modifier.testTag(AppErrorDialogTestTags.WARNING_DIALOG),
                title = stringResource(R.string.warning),
                message = error.message,
                icon = Icons.Default.Warning,
                iconTint = MaterialTheme.colorScheme.tertiary,
                titleColor = MaterialTheme.colorScheme.tertiary,
                confirmButtonText = stringResource(R.string.ok),
                confirmButtonColor = MaterialTheme.colorScheme.tertiary,
                onConfirm = onDismissError,
            )
        }

        Severity.CRITICAL -> {
            ErrorAlert(
                modifier = modifier.testTag(AppErrorDialogTestTags.CRITICAL_DIALOG),
                title = stringResource(R.string.critical_error),
                message = error.message,
                icon = Icons.Default.Error,
                iconTint = MaterialTheme.colorScheme.onErrorContainer,
                titleColor = MaterialTheme.colorScheme.onErrorContainer,
                messageColor = MaterialTheme.colorScheme.onErrorContainer,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                confirmButtonText = stringResource(R.string.close_app),
                isCriticalButton = true,
                onConfirm = {
                    onDismissError()
                    (context as? Activity)?.finish()
                },
            )
        }
    }
}
