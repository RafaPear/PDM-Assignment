package pt.isel.pdm.app

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.screens.settings.SettingsScreenState.Loading.isBackEnabled
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.utils.AppErrorDialog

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
    onBack: (() -> Unit)? = null,
    onOpenDrawer: (() -> Unit)? = null,
    error: AppError? = null,
    onDismissError: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackBarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val topBarContentColor = contentColorFor(backGroundColor)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = backGroundColor,
        topBar = {
            TopAppBar(
                modifier = Modifier.fadingEdge(
                    FadingEdge.TOP,
                    backGroundColor,
                    extraFadeHeight = 1f,
                ),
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
                    containerColor = Color.Transparent,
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
