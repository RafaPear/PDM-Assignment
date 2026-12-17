package pt.isel.pdm.app

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import pt.isel.pdm.app.adapters.datastore.DataStoreCredentialsRepository
import pt.isel.pdm.core.repository.ChatRepository
import pt.isel.pdm.core.repository.CredentialsRepository
import pt.isel.pdm.core.repository.ModelRepository
import pt.isel.pdm.repository.chat.RoomChatRepository
import pt.isel.pdm.repository.models.RoomModelRepository

interface DependenciesContainer {
    val credentialsRepository: CredentialsRepository
    val chatRepository: ChatRepository
    val modelRepository: ModelRepository
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "droid_mentor_preferences"
)

class DroidMentorApplication : Application(), DependenciesContainer {
    override val credentialsRepository: CredentialsRepository by lazy {
        DataStoreCredentialsRepository(store = dataStore)
    }
    override val chatRepository: ChatRepository by lazy {
        RoomChatRepository.create(this)
    }
    override val modelRepository: ModelRepository by lazy {
        RoomModelRepository.create(this)
    }
}
