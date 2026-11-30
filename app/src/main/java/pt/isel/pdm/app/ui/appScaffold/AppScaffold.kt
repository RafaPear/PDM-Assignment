package pt.isel.pdm.app.ui.appScaffold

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
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.utils.FadingEdge
import pt.isel.pdm.app.ui.utils.fadingEdge

/**
 * Test tags used for identifying UI components in automated UI tests.
 */
object AppScreenTestTags {
    const val TOP_BAR_TITLE = "app_screen_top_bar_title"
    const val BACK_BUTTON = "app_screen_back_button"
    const val DRAWER_BUTTON = "app_screen_drawer_button"
}

object AppScreenColors {
    @Composable
    fun background() = MaterialTheme.colorScheme.background

    @Composable
    fun topBarBackground() = Color.Transparent
}

/**
 * Main root scaffold composable for screens in the application.
 *
 * Provides standardized layout structure including top bar, bottom bar, snackbar host,
 * navigation icon (drawer or back button), automatic fading edge effects, and error dialog handling.
 *
 * @param title The title text to display in the top app bar.
 * @param modifier The modifier to apply to the root layout container.
 * @param backGroundColor The background color for the screen and bars.
 * @param onBack Optional callback triggered when the back navigation button is clicked.
 * @param onOpenDrawer Optional callback triggered when the navigation drawer button is clicked.
 * @param error Optional [AppError] instance to render an error dialog when present.
 * @param onDismissError Optional callback triggered when an error dialog is dismissed.
 * @param actions Composable row scope for actions to display at the end of the top app bar.
 * @param bottomBar Optional composable for the bottom navigation or action bar.
 * @param snackBarHost Optional composable for hosting snackbars.
 * @param floatingActionButton Optional composable for a floating action button.
 * @param content The main screen content composable receiving scaffold [PaddingValues].
 */
@Composable
fun AppScreen(
    modifier: Modifier = Modifier,
    title: String = "",
    backGroundColor: Color = AppScreenColors.background(),
    onBack: (() -> Unit)? = null,
    isBackEnabled: Boolean = true,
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
                    edge = FadingEdge.TOP,
                    color = backGroundColor,
                    extraFadeHeight = 1.0f,
                ),
                title = {
                    if (title.isNotBlank()) {
                        Text(
                            text = title,
                            modifier = Modifier.testTag(AppScreenTestTags.TOP_BAR_TITLE),
                        )
                    }
                },
                navigationIcon = {
                    NavigationIcon(
                        onOpenDrawer = onOpenDrawer,
                        onBack = onBack,
                        isBackEnabled = isBackEnabled,
                    )
                },
                actions = actions,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppScreenColors.topBarBackground(),
                    titleContentColor = topBarContentColor,
                    navigationIconContentColor = topBarContentColor,
                    actionIconContentColor = topBarContentColor,
                ),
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
            onDismissError = onDismissError ?: {},
        )
    }
}

/**
 * Renders the navigation icon (Drawer menu icon or Back arrow) in the top app bar.
 *
 * @param modifier The modifier to apply to the navigation icon container.
 * @param onOpenDrawer Callback triggered when drawer icon is clicked.
 * @param onBack Callback triggered when back arrow is clicked.
 * @param isBackEnabled Whether the back button is enabled for user interaction.
 */
@Composable
fun NavigationIcon(
    modifier: Modifier = Modifier,
    onOpenDrawer: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    isBackEnabled: Boolean = true,
) {
    when {
        onOpenDrawer != null -> {
            IconButton(
                onClick = onOpenDrawer,
                modifier = modifier.testTag(AppScreenTestTags.DRAWER_BUTTON),
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = stringResource(R.string.open_drawer),
                )
            }
        }

        onBack != null -> {
            IconButton(
                onClick = onBack,
                enabled = isBackEnabled,
                modifier = modifier.testTag(AppScreenTestTags.BACK_BUTTON),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                )
            }
        }
    }
}

private data class SampleError(
    override val message: String,
    override val severity: Severity,
) : AppError

@Suppress("UnusedPrivateMember")
@ThemePreviews
@Composable
private fun AppScreenPreview(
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

@Suppress("UnusedPrivateMember")
@ThemePreviews
@Composable
private fun AppScreenInfoPreview(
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

@Suppress("UnusedPrivateMember")
@ThemePreviews
@Composable
private fun AppScreenWarningPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        AppScreen(
            title = stringResource(R.string.about),
            onBack = {},
            error = SampleError(
                message = "API key is invalid. Please check your settings.",
                severity = Severity.WARNING,
            ),
        ) {
            Text(text = "Hello Android!")
        }
    }
}

@Suppress("UnusedPrivateMember")
@ThemePreviews
@Composable
private fun AppScreenCriticalPreview(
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
