package pt.isel.pdm.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import pt.isel.pdm.app.ui.screens.about.AboutScreen
import pt.isel.pdm.app.ui.screens.activechat.ActiveChatScreen
import pt.isel.pdm.app.ui.screens.activechat.viewModel.ActiveChatViewModel
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryScreen
import pt.isel.pdm.app.ui.screens.chathistory.ChatHistoryViewModel
import pt.isel.pdm.app.ui.screens.settings.SettingsScreen
import pt.isel.pdm.app.ui.screens.settings.SettingsViewModel
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme

const val APP_TAG: String = "Android_Mentor"

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalSharedTransitionApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PDMAssignmentTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    SharedTransitionLayout {
                        DroidMentorNavigation()
                    }
                }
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

@Serializable
data object ChatHistoryRoute

@Serializable
data class ActiveChatRoute(val chatId: Int? = null, val pageSize: Int = 0) {
    companion object {
        const val KEY_BOUNDS_ANIMATION = "KEY_BOUNDS_ANIMATION"
    }
}

@Serializable
data object SettingsRoute

@Serializable
data object AboutRoute

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.DroidMentorNavigation(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val app = LocalContext.current.applicationContext as DependenciesContainer

    // Initial screen is now a brand-new chat session (like ChatGPT Android app)
    val startDestination = ActiveChatRoute(chatId = null)

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable<ActiveChatRoute> { backStackEntry ->
            val route: ActiveChatRoute = backStackEntry.toRoute()
            val viewModel: ActiveChatViewModel = viewModel(
                factory = ActiveChatViewModel.factory(
                    activeChatId = route.chatId,
                    chatRepository = app.chatRepository,
                    credentialsRepository = app.credentialsRepository,
                    modelRepository = app.modelRepository,
                ),
            )

            ActiveChatScreen(
                viewModel = viewModel,
                skeletonCount = route.pageSize,
                onNavigateToChatHistory = {
                    navController.navigate(ChatHistoryRoute)
                },
                onSelectChat = { chatId ->
                    navController.navigate(
                        ActiveChatRoute(
                            chatId = chatId,
                            pageSize = route.pageSize
                        )
                    ) {
                        popUpTo<ActiveChatRoute> { inclusive = true }
                    }
                },
                onNavigateToSettings = {
                    navController.navigate(SettingsRoute)
                },
                onNavigateToAbout = {
                    navController.navigate(AboutRoute)
                },
                onNewChat = {
                    navController.navigate(ActiveChatRoute(chatId = null, pageSize = 0)) {
                        popUpTo<ActiveChatRoute> { inclusive = true }
                    }
                },
                modifier = Modifier.sharedBounds(
                    sharedContentState =
                        rememberSharedContentState(key = ActiveChatRoute.KEY_BOUNDS_ANIMATION),
                    animatedVisibilityScope = this,
                ),
            )
        }

        composable<ChatHistoryRoute> {
            val viewModel: ChatHistoryViewModel = viewModel(
                factory = ChatHistoryViewModel.factory(
                    onChatSelected = { chatId, pageSize ->
                        navController.navigate(
                            ActiveChatRoute(
                                chatId = chatId,
                                pageSize = pageSize
                            )
                        )
                    },
                    chatRepository = app.chatRepository,
                ),
            )
            ChatHistoryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                modifier = Modifier.sharedBounds(
                    sharedContentState =
                        rememberSharedContentState(key = ActiveChatRoute.KEY_BOUNDS_ANIMATION),
                    animatedVisibilityScope = this,
                ),
            )
        }

        composable<SettingsRoute> {
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.factory(app.credentialsRepository),
            )
            val state by viewModel.state.collectAsState()

            SettingsScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onApiKeyChange = viewModel::onApiKeyChange,
                onSave = viewModel::onSave,
                onSaveErrorDismiss = viewModel::onSaveErrorDismissed,
                onSaveConfirmationShow = viewModel::onSaveConfirmationShown,
            )
        }

        composable<AboutRoute> {
            AboutScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
