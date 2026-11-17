package pt.isel.pdm.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.app.ui.screens.SettingsScreenState
import pt.isel.pdm.app.ui.screens.SettingsViewModel
import pt.isel.pdm.app.ui.screens.about.AboutScreen
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatScreen
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatViewModel
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryScreen
import pt.isel.pdm.app.ui.screens.settings.SettingsScreen
import pt.isel.pdm.app.ui.screens.title.TitleScreen
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.core.Chat

const val APP_TAG: String = "Android_Mentor"
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PDMAssignmentTheme(
                dynamicColor = false
            ) {
                DroidMentorNavigation()
            }
        }
    }

    override fun onStop() {
        super.onStop()
        Log.v(APP_TAG, "onStop called")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.v(APP_TAG, "onDestroy called")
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
            TitleScreen(
                onNavigateToHistory = { navController.navigate("chat_history") },
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToAbout = { navController.navigate("about") }
            )
        }

        composable("chat_history") {
            ChatHistoryScreen(
                onChatSelected = { _ -> navController.navigate("active_chat") },
                onBack = { navController.popBackStack() },
                onNewChat = { navController.navigate("active_chat") }
            )
        }

        composable("active_chat") {
            //TODO
            val viewModel = ActiveChatViewModel.factory(
                chat = Chat(1, "Test Chat"),
                chatRepository = FakeChatRepository()
            )
            ActiveChatScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable("settings") {
            val app = LocalContext.current.applicationContext as DependenciesContainer
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.factory(app.credentialsRepository)
            )
            val state by viewModel.state.collectAsState()

            LaunchedEffect(state) {
                if (state is SettingsScreenState.Saved) {
                    navController.popBackStack()
                }
            }

            val editingState = state as? SettingsScreenState.Editing
            SettingsScreen(
                onBack = { navController.popBackStack() },
                apiKey = editingState?.apiKey.orEmpty(),
                isSaving = editingState?.isSaving ?: false,
                onApiKeyChange = viewModel::updateApiKeyInput,
                onSave = viewModel::saveApiKey
            )
        }

        composable("about") {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}
