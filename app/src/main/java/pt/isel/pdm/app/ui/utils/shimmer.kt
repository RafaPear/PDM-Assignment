package pt.isel.pdm.app.ui.utils

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private const val SHIMMER_OFFSET_START = -300f
private const val SHIMMER_OFFSET_TARGET = 1000f
private const val SHIMMER_WIDTH = 300f
private const val SHIMMER_DURATION_MS = 1200

object ShimmerColors {
    @Composable
    fun default() = MaterialTheme.colorScheme.onSurfaceVariant
}

@Suppress("ModifierComposable")
@Composable
fun Modifier.shimmer(color: Color = ShimmerColors.default()): Modifier {
    val transition = rememberInfiniteTransition(label = "shimmer")

    val translateAnimation by transition.animateFloat(
        initialValue = SHIMMER_OFFSET_START,
        targetValue = SHIMMER_OFFSET_TARGET,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = SHIMMER_DURATION_MS,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer",
    )

    val brush = Brush.linearGradient(
        colors = listOf(
            color.copy(alpha = 0.15f),
            color.copy(alpha = 0.35f),
            color.copy(alpha = 0.15f),
        ),
        start = Offset(translateAnimation, 0f),
        end = Offset(translateAnimation + SHIMMER_WIDTH, 0f),
    )

    return this.background(brush)
}
