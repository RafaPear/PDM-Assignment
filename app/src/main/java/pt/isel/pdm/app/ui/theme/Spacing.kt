package pt.isel.pdm.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Universal 8dp grid spacing scale for layout gaps, paddings, and margins.
 */
@Immutable
data class Spacing(
    val none: Dp = 0.dp,
    val extraSmall: Dp = 4.dp,   // 4dp
    val small: Dp = 8.dp,        // 8dp
    val medium: Dp = 16.dp,      // 16dp
    val large: Dp = 24.dp,       // 24dp
    val extraLarge: Dp = 32.dp,  // 32dp
    val huge: Dp = 48.dp,        // 48dp
)

@Suppress("CompositionLocalAllowlist")
val LocalSpacing = staticCompositionLocalOf { Spacing() }

// How you can access the spacing:
val MaterialTheme.spacing: Spacing
    @Composable
    get() = LocalSpacing.current
