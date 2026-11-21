package pt.isel.pdm.app.ui.screens.activechat.utils

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import kotlinx.coroutines.delay

private const val DEFAULT_TYPEWRITER_DELAY_MS = 35L

@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    delayMillis: Long = DEFAULT_TYPEWRITER_DELAY_MS,
    onAnimationComplete: (() -> Unit)? = null,
) {
    var displayedText by remember(text) { mutableStateOf("") }

    LaunchedEffect(text) {
        displayedText = ""
        for (i in text.indices) {
            displayedText = text.substring(0, i + 1)
            delay(delayMillis)
        }
        onAnimationComplete?.invoke()
    }

    Text(
        text = displayedText,
        modifier = modifier,
        color = color,
        style = style,
    )
}
