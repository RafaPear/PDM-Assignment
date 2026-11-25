package pt.isel.pdm.app

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.spacing

object AppScreenTestTags {
    const val TOP_BAR_TITLE = "app_screen_top_bar_title"
    const val BACK_BUTTON = "app_screen_back_button"
    const val DRAWER_BUTTON = "app_screen_drawer_button"
}

@Composable
fun AppScreen(
    title: String,
    modifier: Modifier = Modifier,
    backGroundColor: Color = MaterialTheme.colorScheme.background,
    topBarColor: Color = MaterialTheme.colorScheme.primaryContainer,
    onBack: (() -> Unit)? = null,
    onOpenDrawer: (() -> Unit)? = null,
    isBackEnabled: Boolean = true,
    error: AppError? = null,
    onDismissError: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackBarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val topBarContentColor = contentColorFor(topBarColor)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = backGroundColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        modifier = Modifier.testTag(AppScreenTestTags.TOP_BAR_TITLE)
                    )
                },
                navigationIcon = {
                    if (onOpenDrawer != null) {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier.testTag(AppScreenTestTags.DRAWER_BUTTON)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = stringResource(R.string.open_drawer),
                            )
                        }
                    } else if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            enabled = isBackEnabled,
                            modifier = Modifier.testTag(AppScreenTestTags.BACK_BUTTON)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                            )
                        }
                    }
                },
                actions = actions,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = topBarColor,
                    titleContentColor = topBarContentColor,
                    navigationIconContentColor = topBarContentColor,
                    actionIconContentColor = topBarContentColor,
                )
            )
        },
        bottomBar = bottomBar,
        snackbarHost = snackBarHost,
        floatingActionButton = floatingActionButton,
        content = content,
    )

    if (error != null) {
        AppErrorDialog(
            error = error,
            onDismissError = onDismissError,
        )
    }
}

private data class ErrorDialogConfig(
    val icon: ImageVector,
    val titleRes: Int,
    val color: Color,
    val containerColor: Color,
    val confirmTextRes: Int,
    val onConfirm: () -> Unit,
)

@Composable
fun AppErrorDialog(
    error: AppError,
    onDismissError: (() -> Unit)? = null,
) {
    val context = LocalContext.current

    val config = when (error.severity) {
        Severity.INFO -> ErrorDialogConfig(
            icon = Icons.Default.Info,
            titleRes = R.string.info,
            color = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            confirmTextRes = R.string.ok,
            onConfirm = { onDismissError?.invoke() },
        )

        Severity.WARNING -> ErrorDialogConfig(
            icon = Icons.Default.Warning,
            titleRes = R.string.warning,
            color = MaterialTheme.colorScheme.tertiary,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            confirmTextRes = R.string.ok,
            onConfirm = { onDismissError?.invoke() },
        )

        Severity.CRITICAL -> ErrorDialogConfig(
            icon = Icons.Default.Error,
            titleRes = R.string.critical_error,
            color = MaterialTheme.colorScheme.onErrorContainer,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            confirmTextRes = R.string.close_app,
            onConfirm = { (context as? Activity)?.finish() },
        )
    }

    AlertDialog(
        onDismissRequest = config.onConfirm,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = config.icon,
                    contentDescription = stringResource(config.titleRes),
                    tint = config.color,
                )
                Text(
                    text = stringResource(config.titleRes),
                    style = MaterialTheme.typography.titleLarge,
                    color = config.color,
                )
            }
        },
        text = {
            val textColor = if (error.severity == Severity.CRITICAL) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            }
            Text(
                text = error.message,
                color = textColor,
            )
        },
        confirmButton = {
            if (error.severity == Severity.CRITICAL) {
                Button(
                    onClick = config.onConfirm,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text(stringResource(config.confirmTextRes))
                }
            } else {
                TextButton(onClick = config.onConfirm) {
                    Text(
                        text = stringResource(config.confirmTextRes),
                        color = config.color,
                    )
                }
            }
        },
        containerColor = config.containerColor,
    )
}

private data class SampleError(
    override val message: String,
    override val severity: Severity,
) : AppError

@ThemePreviews
@Composable
fun AppScreenPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        AppScreen(
            title = stringResource(R.string.about),
            onBack = {},
        ) {
            Text(text = "Hello Android!")
        }
    }
}

@ThemePreviews
@Composable
fun AppScreenInfoPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        AppScreen(
            title = stringResource(R.string.about),
            onBack = {},
            error = SampleError("Settings saved successfully.", Severity.INFO),
        ) {
            Text(text = "Hello Android!")
        }
    }
}

@ThemePreviews
@Composable
fun AppScreenWarningPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        AppScreen(
            title = stringResource(R.string.about),
            onBack = {},
            error = SampleError(
                "API key is invalid. Please check your settings.",
                Severity.WARNING
            ),
        ) {
            Text(text = "Hello Android!")
        }
    }
}

@ThemePreviews
@Composable
fun AppScreenCriticalPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        AppScreen(
            title = stringResource(R.string.about),
            onBack = {},
            error = SampleError("Database corruption error occurred.", Severity.CRITICAL),
        ) {
            Text(text = "Hello Android!")
        }
    }
}
