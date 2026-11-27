package pt.isel.pdm.app.ui.screens.activechat.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.dimensions
import pt.isel.pdm.app.ui.theme.spacing
import kotlin.time.Duration.Companion.seconds

private val TOTAL_RESPONSE_ANIMATION_DURATION = 1.seconds

@Composable
fun MessageBubble(
    text: String,
    isUser: Boolean,
    modifier: Modifier = Modifier,
    isAnimated: Boolean = false,
    onAnimationComplete: (() -> Unit)? = null,
) = if (isUser) {
    MessageBubbleUser(text = text, modifier = modifier)
} else {
    MessageBubbleAssistant(
        text = text,
        isAnimated = isAnimated,
        modifier = modifier,
        onAnimationComplete = onAnimationComplete,
    )
}

@Composable
fun MessageBubbleUser(
    text: String,
    modifier: Modifier = Modifier,
    backGroundColor: Color = MaterialTheme.colorScheme.primary,
    textColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    val shape = RoundedCornerShape(
        MaterialTheme.dimensions.cornerRadius,
        MaterialTheme.dimensions.cornerRadius,
        0.dp,
        MaterialTheme.dimensions.cornerRadius,
    )

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = MaterialTheme.dimensions.messageMaxWidth)
                .clip(shape)
                .background(backGroundColor)
                .padding(MaterialTheme.dimensions.messagePaddingHorizontal),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(
                text = text,
                color = textColor,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
fun MessageBubbleAssistant(
    text: String,
    isAnimated: Boolean,
    modifier: Modifier = Modifier,
    onAnimationComplete: (() -> Unit)? = null,
    backGroundColor: Color = MaterialTheme.colorScheme.inverseOnSurface,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    val shape = RoundedCornerShape(
        MaterialTheme.dimensions.cornerRadius,
        MaterialTheme.dimensions.cornerRadius,
        MaterialTheme.dimensions.cornerRadius,
        0.dp,
    )

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = MaterialTheme.dimensions.messageMaxWidth)
                .clip(shape)
                .background(backGroundColor)
                .padding(MaterialTheme.dimensions.messagePaddingHorizontal),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (isAnimated) {
                TypewriterText(
                    text = text,
                    color = textColor,
                    style = MaterialTheme.typography.bodyLarge,
                    delayMillis = TOTAL_RESPONSE_ANIMATION_DURATION.inWholeMilliseconds / text.length,
                    onAnimationComplete = onAnimationComplete,
                )
            } else {
                Text(
                    text = text,
                    color = textColor,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@ThemePreviews
@Preview
@Composable
private fun MessageBubbleUserPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.medium),
        ) {
            MessageBubbleUser(text = "Hello! Can you help me with Jetpack Compose?")
        }
    }
}

@ThemePreviews
@Preview
@Composable
private fun MessageBubbleAssistantPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.medium),
        ) {
            MessageBubbleAssistant(
                text = "Sure! In Jetpack Compose, state drives the UI.",
                isAnimated = false,
            )
        }
    }
}
