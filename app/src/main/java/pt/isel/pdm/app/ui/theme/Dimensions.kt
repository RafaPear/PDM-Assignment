package pt.isel.pdm.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Custom component dimensions and shape metrics.
 */
@Immutable
data class Dimensions(
    val buttonHeight: Dp = 56.dp,
    val cardElevation: Dp = 4.dp,
    val messageMaxWidth: Dp = 280.dp,
    val messagePaddingHorizontal: Dp = 12.dp,
    val screenBottomSpacer: Dp = 100.dp,
    val smallCornerRadius: Dp = 8.dp,
    val mediumCornerRadius: Dp = 12.dp,
    val cornerRadius: Dp = 16.dp,
)

@Suppress("CompositionLocalAllowlist")
val LocalDimensions = staticCompositionLocalOf { Dimensions() }

// How you can access the dimensions:
val MaterialTheme.dimensions: Dimensions
    @Composable
    get() = LocalDimensions.current
