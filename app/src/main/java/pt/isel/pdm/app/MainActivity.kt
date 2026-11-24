package pt.isel.pdm.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pt.isel.pdm.app.ui.screens.about.AboutScreen
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatScreen
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatViewModel
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryScreen
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryViewModel
import pt.isel.pdm.app.ui.screens.settings.SettingsScreen
import pt.isel.pdm.app.ui.screens.settings.SettingsViewModel
import pt.isel.pdm.app.ui.screens.title.TitleScreen
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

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
            val app = LocalContext.current.applicationContext as DependenciesContainer
            val viewModel: ChatHistoryViewModel = viewModel(
                factory = ChatHistoryViewModel.factory(
                    onChatSelected = { chatId ->
                        if (chatId != null) {
                            navController.navigate("active_chat?chatId=$chatId")
                        } else {
                            navController.navigate("active_chat")
                        }
                    },
                    chatRepository = app.chatRepository,
                )
            )
            ChatHistoryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = "active_chat?chatId={chatId}",
            arguments = listOf(
                navArgument("chatId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val chatIdArg = backStackEntry.arguments?.getInt("chatId")
            val chatId = if (chatIdArg != null && chatIdArg > 0) chatIdArg else null
            val app = LocalContext.current.applicationContext as DependenciesContainer

            val viewModel: ActiveChatViewModel = viewModel(
                factory = ActiveChatViewModel.factory(
                    activeChatId = chatId,
                    chatRepository = app.chatRepository,
                )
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

            SettingsScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onApiKeyChange = viewModel::onApiKeyChange,
                onSave = viewModel::onSave,
                onSaveErrorDismissed = viewModel::onSaveErrorDismissed,
                onSaveConfirmationShown = viewModel::onSaveConfirmationShown
            )
        }

        composable("about") {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}
