package pt.isel.pdm.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import pt.isel.pdm.ui.theme.DynamicColorProvider
import pt.isel.pdm.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.ui.theme.ThemePreviews

@Composable
fun ChatHistoryScreen(
    onChatSelected: (chatId: Int) -> Unit
) {
    val dummyChats = listOf(
        Pair(1, "How to implement Compose Navigation?"),
        Pair(2, "Explain Coroutines")
    )


    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (dummyChats.isEmpty()) {
            item {
                Text(
                    text = "No previous conversations found.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(dummyChats) { chat ->
                ChatHistoryItem(
                    title = chat.second,
                    onClick = { onChatSelected(chat.first) }
                )
            }
        }
    }
}

@Composable
fun ChatHistoryItem(title: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                modifier = Modifier.padding(16.dp),
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@ThemePreviews
@Composable
fun ChatHistoryScreenPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        ChatHistoryScreen(onChatSelected = {})
    }
}
