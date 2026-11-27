package pt.isel.pdm.app

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private const val HIGH_ALPHA = 0.95f
private const val MEDIUM_ALPHA = 0.75f

private const val FADE_STOP_START = 0.1f
private const val FADE_STOP_MIDDLE = 0.4f
private const val FADE_STOP_REVERSE_MIDDLE = 0.6f
private const val FADE_STOP_REVERSE_END = 0.9f
private const val DEFAULT_EXTRA_FADE_HEIGHT_FACTOR = 0.5f

enum class FadingEdge {
    TOP,
    BOTTOM,
}

object FadingBrush {
    fun top(
        color: Color,
        startY: Float = 0f,
        endY: Float = Float.POSITIVE_INFINITY,
    ): Brush = Brush.verticalGradient(
        colorStops = arrayOf(
            FADE_STOP_START to color.copy(alpha = HIGH_ALPHA),
            FADE_STOP_MIDDLE to color.copy(alpha = MEDIUM_ALPHA),
            1f to Color.Transparent,
        ),
        startY = startY,
        endY = endY,
    )

    fun bottom(
        color: Color,
        startY: Float = 0f,
        endY: Float = Float.POSITIVE_INFINITY,
    ): Brush = Brush.verticalGradient(
        colorStops = arrayOf(
            0.0f to Color.Transparent,
            FADE_STOP_REVERSE_MIDDLE to color.copy(alpha = MEDIUM_ALPHA),
            FADE_STOP_REVERSE_END to color.copy(alpha = HIGH_ALPHA),
            1.0f to color.copy(alpha = HIGH_ALPHA),
        ),
        startY = startY,
        endY = endY,
    )
}

fun Modifier.fadingEdge(
    edge: FadingEdge,
    color: Color,
    extraFadeHeight: Float = DEFAULT_EXTRA_FADE_HEIGHT_FACTOR,
): Modifier = this.drawBehind {
    val width = size.width
    val height = size.height
    val extraPx = height * extraFadeHeight

    val (topLeft, drawSize, brush) = when (edge) {
        FadingEdge.TOP -> {
            val startY = 0f
            val endY = height + extraPx
            Triple(
                Offset.Zero,
                Size(width, endY),
                FadingBrush.top(color, startY = startY, endY = endY),
            )
        }

        FadingEdge.BOTTOM -> {
            val startY = -extraPx
            val endY = height
            Triple(
                Offset(0f, startY),
                Size(width, height + extraPx),
                FadingBrush.bottom(color, startY = startY, endY = endY),
            )
        }
    }

    drawRect(
        brush = brush,
        topLeft = topLeft,
        size = drawSize,
    )
}
