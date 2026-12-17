package pt.isel.pdm.app.ui.appScaffold

import android.app.Activity
import android.util.Log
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

object AppErrorDialogColors {
    @Composable
    fun info() = MaterialTheme.colorScheme.primary

    @Composable
    fun warning() = MaterialTheme.colorScheme.tertiary

    @Composable
    fun criticalText() = MaterialTheme.colorScheme.onErrorContainer

    @Composable
    fun criticalBackground() = MaterialTheme.colorScheme.errorContainer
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
                iconTint = AppErrorDialogColors.info(),
                titleColor = AppErrorDialogColors.info(),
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
                iconTint = AppErrorDialogColors.warning(),
                titleColor = AppErrorDialogColors.warning(),
                confirmButtonText = stringResource(R.string.ok),
                confirmButtonColor = AppErrorDialogColors.warning(),
                onConfirm = onDismissError,
            )
        }

        Severity.CRITICAL -> {
            Log.e("AppErrorDialog", "Critical error: ${error.message}")
            ErrorAlert(
                modifier = modifier.testTag(AppErrorDialogTestTags.CRITICAL_DIALOG),
                title = stringResource(R.string.critical_error),
                message = error.message,
                icon = Icons.Default.Error,
                iconTint = AppErrorDialogColors.criticalText(),
                titleColor = AppErrorDialogColors.criticalText(),
                messageColor = AppErrorDialogColors.criticalText(),
                containerColor = AppErrorDialogColors.criticalBackground(),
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
