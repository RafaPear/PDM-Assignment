package pt.isel.pdm.app.ui.screens.activechat.utils

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatTestTags
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.dimensions
import pt.isel.pdm.app.ui.theme.spacing

private const val DISABLED_ICON_ALPHA = 0.38f

object ChatInputBarColors {
    @Composable
    fun focusedBorder() = MaterialTheme.colorScheme.primary

    @Composable
    fun unfocusedBorder() =
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)

    @Composable
    fun container() = MaterialTheme.colorScheme.surfaceVariant

    @Composable
    fun placeholder() =
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)

    @Composable
    fun sendButton(inputText: String) =
        if (inputText.isNotBlank()) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_ICON_ALPHA)
        }

    @Composable
    fun cancelButton() = MaterialTheme.colorScheme.error
}

@Composable
fun ChatInputBar(
    onSendMessage: (String) -> Unit,
    onCancel: () -> Unit,
    isSending: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var inputText by rememberSaveable { mutableStateOf("") }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(MaterialTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            enabled = enabled,
            modifier = Modifier
                .weight(1f)
                .testTag(ActiveChatTestTags.MESSAGE_INPUT),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ChatInputBarColors.focusedBorder(),
                unfocusedBorderColor = ChatInputBarColors.unfocusedBorder(),
                focusedContainerColor = ChatInputBarColors.container(),
                unfocusedContainerColor = ChatInputBarColors.container(),
            ),
            placeholder = {
                Text(
                    text = stringResource(R.string.message_placeholder),
                    color = ChatInputBarColors.placeholder(),
                )
            },
            shape = RoundedCornerShape(MaterialTheme.dimensions.cornerRadius),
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
                modifier = Modifier
                    .padding(start = MaterialTheme.spacing.small),
            ) {
                Icon(
                    modifier = Modifier.testTag(ActiveChatTestTags.SEND_BUTTON),
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.send),
                    tint = ChatInputBarColors.sendButton(inputText),
                )
            }
        } else {
            IconButton(
                onClick = onCancel,
                modifier = Modifier
                    .padding(start = MaterialTheme.spacing.small),
            ) {
                Icon(
                    modifier = Modifier.testTag(ActiveChatTestTags.CANCEL_BUTTON),
                    imageVector = Icons.Default.Stop,
                    contentDescription = stringResource(R.string.cancel),
                    tint = ChatInputBarColors.cancelButton(),
                )
            }
        }
    }
}

@ThemePreviews
@Preview
@Composable
private fun ChatInputBarIdlePreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        Column(modifier = Modifier.fillMaxWidth()) {
            ChatInputBar(
                onSendMessage = {},
                onCancel = {},
                isSending = false,
            )
        }
    }
}

@ThemePreviews
@Preview
@Composable
private fun ChatInputBarSendingPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        Column(modifier = Modifier.fillMaxWidth()) {
            ChatInputBar(
                onSendMessage = {},
                onCancel = {},
                isSending = true,
            )
        }
    }
}
