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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import pt.isel.pdm.R
import pt.isel.pdm.app.AppScreen
import pt.isel.pdm.app.ui.theme.dimensions
import pt.isel.pdm.app.ui.theme.spacing
import pt.isel.pdm.core.Message

@Composable
fun ActiveChatView(state: ActiveChatUiState, onBack: () -> Unit, onSendMessage: (String) -> Unit) {
    AppScreen(
        title = stringResource(R.string.active_chat),
        onBack = onBack,
        bottomBar = { ChatInputBar(onSendMessage) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = MaterialTheme.spacing.medium),
            state = rememberLazyListState(),
            reverseLayout = true
        ) {
            itemsIndexed(state.chat.toList()) { _, message ->
                MessageBubble(
                    text = message.content,
                    isUser = message is Message.MessageUser
                )
            }
        }
    }
}


@Composable
fun MessageBubble(text: String, isUser: Boolean) {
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
            Text(
                text = text,
                color = textColor,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
fun ChatInputBar(onSendMessage: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(MaterialTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = "",
            onValueChange = {},
            modifier = Modifier.weight(1f),
            placeholder = { Text(stringResource(R.string.message_placeholder)) },
            shape = RoundedCornerShape(MaterialTheme.dimensions.cornerRadius)
        )

        IconButton(
            onClick = { onSendMessage("") },
            modifier = Modifier.padding(start = MaterialTheme.spacing.small)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = stringResource(R.string.send),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
