package pt.isel.pdm.app

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.unit.dp
import pt.isel.pdm.app.ui.screens.AboutScreen
import pt.isel.pdm.app.ui.screens.ActiveChatScreen
import pt.isel.pdm.app.ui.screens.ChatHistoryScreen
import pt.isel.pdm.app.ui.screens.ChatInputBar
import pt.isel.pdm.app.ui.screens.SettingsScreen
import pt.isel.pdm.app.ui.screens.TitleScreen

enum class Screens {
    ABOUT,
    ACTIVE_CHAT,
    CHAT_HISTORY,
    SETTINGS,
    TITLE
}

@Composable
fun MutableState<Screens>.CreateScreen() {
    val state = this
    when (state.value) {
        Screens.ABOUT -> {
            AppScreen(
                title = "About",
                onBack = { state.value = Screens.TITLE }
            ) {
                AboutScreen()
            }
        }

        Screens.ACTIVE_CHAT -> {
            AppScreen(
                title = "Active Chat",
                onBack = { state.value = Screens.TITLE },
                bottomBar = {
                    ChatInputBar(
                        onSendMessage = { /* TODO */ }
                    )
                },
                contentPadding = 0.dp
            ) {
                ActiveChatScreen()
            }
        }

        Screens.CHAT_HISTORY -> {
            AppScreen(
                title = "Chat History",
                onBack = { state.value = Screens.TITLE },
                floatingActionButton = {
                    FloatingActionButton(onClick = { state.value = Screens.ACTIVE_CHAT }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "New Chat")
                    }
                },
                contentPadding = 0.dp
            ) {
                ChatHistoryScreen(
                    onChatSelected = { state.value = Screens.ACTIVE_CHAT }
                )
            }
        }

        Screens.SETTINGS -> {
            AppScreen(
                title = "Settings",
                onBack = { state.value = Screens.TITLE }
            ) {
                SettingsScreen()
            }
        }

        Screens.TITLE -> {
            AppScreen(
                title = "DroidMentor"
            ) {
                TitleScreen(
                    onNavigateToHistory = { state.value = Screens.CHAT_HISTORY },
                    onNavigateToSettings = { state.value = Screens.SETTINGS },
                    onNavigateToAbout = { state.value = Screens.ABOUT }
                )
            }
        }
    }
}
