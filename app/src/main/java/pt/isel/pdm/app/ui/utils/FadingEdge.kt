package pt.isel.pdm.app.ui.utils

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

object FadingEdgeColors {
    val Transparent = Color.Transparent
}

/**
 * Specifies the target edge for applying a vertical fading gradient effect.
 */
enum class FadingEdge {
    /** Fading gradient extending downwards from the top edge. */
    TOP,

    /** Fading gradient extending upwards from the bottom edge. */
    BOTTOM,
}

/**
 * Factory object for building vertical gradient [Brush] instances configured for top and bottom fading edges.
 */
object FadingBrush {
    /**
     * Creates a vertical gradient brush fading from opaque color at top to transparent at bottom.
     *
     * @param color The base background color to fade from.
     * @param startY Starting Y coordinate in pixels.
     * @param endY Ending Y coordinate in pixels.
     * @return A vertical gradient [Brush].
     */
    fun top(
        color: Color,
        startY: Float = 0.0f,
        endY: Float = Float.POSITIVE_INFINITY,
    ): Brush = Brush.verticalGradient(
        colorStops = arrayOf(
            FADE_STOP_START to color.copy(alpha = HIGH_ALPHA),
            FADE_STOP_MIDDLE to color.copy(alpha = MEDIUM_ALPHA),
            1f to FadingEdgeColors.Transparent,
        ),
        startY = startY,
        endY = endY,
    )

    /**
     * Creates a vertical gradient brush fading from transparent at top to opaque color at bottom.
     *
     * @param color The base background color to fade into.
     * @param startY Starting Y coordinate in pixels.
     * @param endY Ending Y coordinate in pixels.
     * @return A vertical gradient [Brush].
     */
    fun bottom(
        color: Color,
        startY: Float = 0f,
        endY: Float = Float.POSITIVE_INFINITY,
    ): Brush = Brush.verticalGradient(
        colorStops = arrayOf(
            0.0f to FadingEdgeColors.Transparent,
            FADE_STOP_REVERSE_MIDDLE to color.copy(alpha = MEDIUM_ALPHA),
            FADE_STOP_REVERSE_END to color.copy(alpha = HIGH_ALPHA),
            1.0f to color.copy(alpha = HIGH_ALPHA),
        ),
        startY = startY,
        endY = endY,
    )
}

/**
 * Modifier extension that draws a vertical fading background gradient extending past the bounds of the component.
 *
 * Uses `drawBehind` so the visual gradient overlay extends into adjacent content without altering the measured
 * layout bounds of the host component in Scaffold or layout parent.
 *
 * @param edge The [FadingEdge] direction ([FadingEdge.TOP] or [FadingEdge.BOTTOM]).
 * @param color The base background color for the fading gradient.
 * @param extraFadeHeight Factor relative to the component height specifying how far the fade extends.
 */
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

            Triple(
                Offset(0f, startY),
                Size(width, height + extraPx),
                FadingBrush.bottom(color, startY = startY, endY = height),
            )
        }
    }

    drawRect(
        brush = brush,
        topLeft = topLeft,
        size = drawSize,
    )
}
