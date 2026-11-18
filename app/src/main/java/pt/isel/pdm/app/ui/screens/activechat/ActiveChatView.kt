package pt.isel.pdm.app.ui.screens.activechat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import pt.isel.pdm.R
import pt.isel.pdm.app.AppScreen
import pt.isel.pdm.app.ui.theme.dimensions
import pt.isel.pdm.app.ui.theme.spacing
import pt.isel.pdm.core.Message
import kotlin.time.Duration.Companion.seconds

@Composable
fun ActiveChatView(
    state: ActiveChatUiState,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onCancel: () -> Unit,
    onRendered: () -> Unit = {},
) {
    val isWaitingOrDisplaying =
        state is ActiveChatUiState.WaitingResponse || state is ActiveChatUiState.DisplayingResponse
    val isDisplayingResponse = state is ActiveChatUiState.DisplayingResponse

    AppScreen(
        title = stringResource(R.string.active_chat),
        onBack = onBack,
        bottomBar = {
            ChatInputBar(
                onSendMessage = onSendMessage,
                onCancel = onCancel,
                isSending = isWaitingOrDisplaying,
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = MaterialTheme.spacing.medium),
            state = rememberLazyListState(),
            reverseLayout = true
        ) {
            itemsIndexed(state.chat.toList().reversed()) { index, message ->
                val isAnimated =
                    index == 0 && isDisplayingResponse && message !is Message.MessageUser
                MessageBubble(
                    text = message.content,
                    isUser = message is Message.MessageUser,
                    isAnimated = isAnimated,
                    onAnimationComplete = if (isAnimated) onRendered else null,
                )
            }
        }
    }
}

@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    delayMillis: Long = 35L,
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

@Composable
fun MessageBubble(
    text: String,
    isUser: Boolean,
    isAnimated: Boolean = false,
    onAnimationComplete: (() -> Unit)? = null,
) {
    val backgroundColor = if (isUser) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }

    val textColor = if (isUser) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }

    val alignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart

    val shape = if (isUser) {
        RoundedCornerShape(
            MaterialTheme.dimensions.cornerRadius,
            MaterialTheme.dimensions.cornerRadius,
            0.dp,
            MaterialTheme.dimensions.cornerRadius
        )
    } else {
        RoundedCornerShape(
            MaterialTheme.dimensions.cornerRadius,
            MaterialTheme.dimensions.cornerRadius,
            MaterialTheme.dimensions.cornerRadius,
            0.dp
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacing.extraSmall),
        contentAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = MaterialTheme.dimensions.messageMaxWidth)
                .clip(shape)
                .background(backgroundColor)
                .padding(MaterialTheme.dimensions.messagePaddingHorizontal)
        ) {
            if (isAnimated && !isUser) {
                TypewriterText(
                    text = text,
                    color = textColor,
                    style = MaterialTheme.typography.bodyLarge,
                    delayMillis = 1.seconds.inWholeMilliseconds / text.length.toLong(),
                    onAnimationComplete = onAnimationComplete,
                )
            } else {
                Text(
                    text = text,
                    color = textColor,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
fun ChatInputBar(
    onSendMessage: (String) -> Unit,
    onCancel: () -> Unit,
    isSending: Boolean = false,
) {
    var inputText by rememberSaveable { mutableStateOf("") }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(MaterialTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            enabled = !isSending,
            modifier = Modifier.weight(1f),
            placeholder = { Text(stringResource(R.string.message_placeholder)) },
            shape = RoundedCornerShape(MaterialTheme.dimensions.cornerRadius)
        )

        if (!isSending) {
            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        onSendMessage(inputText)
                        inputText = ""
                    }
                },
                enabled = inputText.isNotBlank(),
                modifier = Modifier.padding(start = MaterialTheme.spacing.small)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.send),
                    tint = if (inputText.isNotBlank())
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface.copy(
                        alpha = 0.38f
                    )
                )
            }
        } else {
            IconButton(
                onClick = onCancel,
                modifier = Modifier.padding(start = MaterialTheme.spacing.small)
            ) {
                Icon(
                    imageVector = Icons.Default.Stop,
                    contentDescription = stringResource(R.string.cancel),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
