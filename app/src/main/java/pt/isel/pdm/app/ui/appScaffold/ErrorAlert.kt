package pt.isel.pdm.app.ui.appScaffold

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import pt.isel.pdm.app.ui.theme.spacing

object ErrorAlertColors {
    @Composable
    fun defaultText() = Color.Unspecified

    @Composable
    fun background() = MaterialTheme.colorScheme.surfaceContainerHigh

    @Composable
    fun criticalButtonBackground() = MaterialTheme.colorScheme.error

    @Composable
    fun criticalButtonContent() = MaterialTheme.colorScheme.onError
}

object ErrorAlertTestTags {
    const val TITLE = "error_alert_title"
    const val MESSAGE = "error_alert_message"
    const val CONFIRM_BUTTON = "error_alert_confirm_button"
    const val CRITICAL_BUTTON = "error_alert_critical_button"
}

@Composable
fun ErrorAlert(
    title: String,
    message: String,
    icon: ImageVector,
    iconTint: Color,
    confirmButtonText: String,
    modifier: Modifier = Modifier,
    titleColor: Color = ErrorAlertColors.defaultText(),
    messageColor: Color = ErrorAlertColors.defaultText(),
    containerColor: Color = ErrorAlertColors.background(),
    confirmButtonColor: Color = ErrorAlertColors.defaultText(),
    isCriticalButton: Boolean = false,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onConfirm,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                )
                Text(
                    modifier = Modifier.testTag(ErrorAlertTestTags.TITLE),
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = titleColor,
                )
            }
        },
        text = {
            Text(
                modifier = Modifier.testTag(ErrorAlertTestTags.MESSAGE),
                text = message,
                color = messageColor,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            if (isCriticalButton) {
                Button(
                    modifier = Modifier.testTag(ErrorAlertTestTags.CRITICAL_BUTTON),
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorAlertColors.criticalButtonBackground(),
                        contentColor = ErrorAlertColors.criticalButtonContent(),
                    ),
                ) {
                    Text(confirmButtonText)
                }
            } else {
                TextButton(
                    modifier = Modifier.testTag(ErrorAlertTestTags.CONFIRM_BUTTON),
                    onClick = onConfirm,
                ) {
                    Text(
                        text = confirmButtonText,
                        color = confirmButtonColor,
                    )
                }
            }
        },
        containerColor = containerColor,
    )
}
