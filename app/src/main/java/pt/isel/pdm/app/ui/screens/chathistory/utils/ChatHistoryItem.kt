package pt.isel.pdm.app.ui.screens.chathistory.utils

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.dimensions
import pt.isel.pdm.app.ui.theme.spacing
import pt.isel.pdm.app.ui.utils.TextLoading
import pt.isel.pdm.core.Chat

object ChatHistoryItemColors {
    @Composable
    fun cardBackground() = MaterialTheme.colorScheme.surfaceVariant

    @Composable
    fun cardContent() = MaterialTheme.colorScheme.onSurfaceVariant

    @Composable
    fun deleteButton(hasChat: Boolean) =
        if (hasChat) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
        }
}

@Composable
fun ChatHistoryItem(
    chat: Chat?,
    modifier: Modifier = Modifier,
    deleteButtonModifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onDelete: () -> Unit = {},
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = chat != null, onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = ChatHistoryItemColors.cardBackground(),
            contentColor = ChatHistoryItemColors.cardContent(),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = MaterialTheme.dimensions.cardElevation),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.medium),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (chat != null) {
                Text(
                    text = chat.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ChatHistoryItemColors.cardContent(),
                    modifier = Modifier.weight(1f),
                )
            } else {
                TextLoading(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                    horizontalAlignment = Alignment.Start
                )
            }

            IconButton(
                onClick = onDelete,
                enabled = chat != null,
                modifier = deleteButtonModifier,
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.cancel),
                    tint = ChatHistoryItemColors.deleteButton(hasChat = chat != null),
                )
            }
        }
    }
}

@ThemePreviews
@Preview
@Composable
private fun ChatHistoryItemPreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ChatHistoryItem(
            chat = Chat(1, "Sample Chat Title"),
            onClick = {},
            onDelete = {},
        )
    }
}


@ThemePreviews
@Preview
@Composable
private fun ChatHistoryLoadingItemPreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ChatHistoryItem(
            chat = null,
            onClick = {},
            onDelete = {},
        )
    }
}