package pt.isel.pdm.app.ui.screens.activechat.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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
import pt.isel.pdm.app.ui.utils.TextLoading
import kotlin.time.Duration.Companion.seconds

private val TOTAL_RESPONSE_ANIMATION_DURATION = 1.seconds
private const val MIN_RESPONSE_CHARACTER_DELAY_MS = 8L

object MessageBubbleColors {
    @Composable
    fun userBackground() = MaterialTheme.colorScheme.primary

    @Composable
    fun userText() = MaterialTheme.colorScheme.onPrimary

    @Composable
    fun assistantBackground() = MaterialTheme.colorScheme.inverseOnSurface

    @Composable
    fun assistantText() = MaterialTheme.colorScheme.onSurface
}

@Composable
fun MessageBubble(
    text: String,
    isUser: Boolean,
    modifier: Modifier = Modifier,
    modifierText: Modifier = Modifier,
    isAnimated: Boolean = false,
    onAnimationComplete: (() -> Unit)? = null,
) = if (isUser) {
    MessageBubbleUser(
        modifier = modifier,
    ) {
        Text(
            modifier = modifierText,
            text = text,
            color = MessageBubbleColors.userText(),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
} else {
    MessageBubbleAssistant(
        modifier = modifier,
    ) {
        if (isAnimated) {
            TypewriterText(
                modifier = modifierText,
                text = text,
                color = MessageBubbleColors.assistantText(),
                style = MaterialTheme.typography.bodyLarge,
                delayMillis = (
                        TOTAL_RESPONSE_ANIMATION_DURATION.inWholeMilliseconds /
                                text.length.coerceAtLeast(1)
                        ).coerceAtLeast(MIN_RESPONSE_CHARACTER_DELAY_MS),
                onAnimationComplete = onAnimationComplete,
            )
        } else {
            Text(
                modifier = modifierText,
                text = text,
                color = MessageBubbleColors.assistantText(),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
fun LoadingMessageBubble(
    isUser: Boolean,
    modifier: Modifier = Modifier,
) = if (isUser) {
    MessageBubbleUser(modifier = modifier) {
        TextLoading(
            color = MessageBubbleColors.userText(),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)
        )
    }
} else {
    MessageBubbleAssistant(
        modifier = modifier
    ) {
        TextLoading(
            color = MessageBubbleColors.assistantText(),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)
        )
    }
}


@Composable
private fun MessageBubbleUser(
    modifier: Modifier = Modifier,
    backGroundColor: Color = MessageBubbleColors.userBackground(),
    content: @Composable () -> Unit,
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
            content()
        }
    }
}

@Composable
private fun MessageBubbleAssistant(
    modifier: Modifier = Modifier,
    backGroundColor: Color = MessageBubbleColors.assistantBackground(),
    content: @Composable () -> Unit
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
            content()
        }
    }
}

@ThemePreviews
@Preview
@Composable
private fun MessageBubblePreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.medium),
        ) {
            MessageBubble(
                text = "Hello! Can you help me with Jetpack Compose?",
                isUser = true,
            )

            Spacer(Modifier.padding(MaterialTheme.spacing.medium))

            MessageBubble(
                text = "Sure! Jetpack Compose is Android's modern toolkit for building native UI.",
                isUser = false,
            )
        }
    }
}

@ThemePreviews
@Preview
@Composable
private fun MessageBubbleSkeletonPreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            LoadingMessageBubble(
                isUser = true,
            )

            Spacer(Modifier.padding(MaterialTheme.spacing.medium))

            LoadingMessageBubble(
                isUser = false,
            )
        }
    }
}
