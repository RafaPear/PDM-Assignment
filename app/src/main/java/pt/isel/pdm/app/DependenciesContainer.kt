package pt.isel.pdm.app

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import pt.isel.pdm.app.adapters.datastore.DataStoreCredentialsRepository
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.repositorys.ChatRepository
import pt.isel.pdm.core.repositorys.CredentialsRepository

const val NUMBER_CHATS = 50

interface DependenciesContainer {
    val credentialsRepository: CredentialsRepository
    val chatRepository: ChatRepository
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "droid_mentor_preferences"
)

private fun createInitialChats(): List<Chat> =
    (1..NUMBER_CHATS).map { index ->
        Chat(
            id = index,
            title = "Chat $index: " + when (index % 5) {
                0 -> "cenas"
                1 -> "asadas"
                2 -> "Jetpack Compose State & Recomposition"
                3 -> "DataStore vs Room for Persistence"
                else -> "Architecture Components in Android"
            }
        )
    }


class DroidMentorApplication : Application(), DependenciesContainer {
    override val credentialsRepository: CredentialsRepository by lazy {
        DataStoreCredentialsRepository(store = dataStore)
    }
    override val chatRepository: ChatRepository by lazy {
        FakeChatRepository(initialChats = createInitialChats())
    }
}