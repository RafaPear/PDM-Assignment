package pt.isel.pdm.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import pt.isel.pdm.app.ui.screens.AboutScreen
import pt.isel.pdm.app.ui.screens.ActiveChatScreen
import pt.isel.pdm.app.ui.screens.ChatHistoryScreen
import pt.isel.pdm.app.ui.screens.ChatInputBar
import pt.isel.pdm.app.ui.screens.SettingsScreen
import pt.isel.pdm.app.ui.screens.TitleScreen
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PDMAssignmentTheme(
                darkTheme = false,
                dynamicColor = true
            ) {
                DroidMentorNavigation()
            }
        }
    }
}

@Composable
fun DroidMentorNavigation() {
    val navController = rememberNavController()
    
    // According to the expected flow designed on the assignment description:
    // If a last active chat exists, the app should start there.

    // For now, we simulate "no active chat" by defaulting to 'title'.
    // Soon will read this state from a repository or DataStore and
    // conditionally set the startDestination to "active_chat" or "title".
    val startDestination = "title"

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("title") {
            AppScreen(
                title = "DroidMentor"
            ) {
                TitleScreen(
                    onNavigateToHistory = { navController.navigate("chat_history") },
                    onNavigateToSettings = { navController.navigate("settings") },
                    onNavigateToAbout = { navController.navigate("about") }
                )
            }
        }

        composable("chat_history") {
            AppScreen(
                title = "Chat History",
                onBack = { navController.popBackStack() },
                floatingActionButton = {
                    FloatingActionButton(onClick = { navController.navigate("active_chat") }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "New Chat")
                    }
                },
                contentPadding = 0.dp
            ) {
                ChatHistoryScreen(
                    onChatSelected = { _ -> navController.navigate("active_chat") }
                )
            }
        }

        composable("active_chat") {
            AppScreen(
                title = "Active Chat",
                onBack = {
                    // Navigate back to where we came from (Title or History)
                    navController.popBackStack()
                },
                bottomBar = {
                    ChatInputBar(
                        onSendMessage = { /* TODO: Send to Gemini API */ }
                    )
                },
                contentPadding = 0.dp
            ) {
                ActiveChatScreen()
            }
        }

        composable("settings") {
            AppScreen(
                title = "Settings",
                onBack = { navController.popBackStack() }
            ) {
                SettingsScreen()
            }
        }

        composable("about") {
            AppScreen(
                title = "About",
                onBack = { navController.popBackStack() }
            ) {
                AboutScreen()
            }
        }
    }
}
