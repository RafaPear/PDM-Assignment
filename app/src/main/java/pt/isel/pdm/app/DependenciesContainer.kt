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
import pt.isel.pdm.utils.onFailure

const val NUMBER_CHATS = 50
private const val NUMBER_MESSAGES_PER_CHAT = 50
private const val FIRST_MESSAGE_INDEX = 1
private const val LAST_MESSAGE_INDEX = NUMBER_MESSAGES_PER_CHAT - 1

interface DependenciesContainer {
    val credentialsRepository: CredentialsRepository
    val chatRepository: ChatRepository
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "droid_mentor_preferences"
)

private fun createInitialChats(): List<Chat> =
    (1..NUMBER_CHATS).map { index ->
        buildChat(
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

private fun buildChat(id: Int, title: String): Chat = Chat.restore(
    id = id,
    title = title,
    listOf(
        "Hello! Can you help me with Jetpack Compose?",
        "Sure! Jetpack Compose is Android's modern toolkit for building native UI.",
    ).let { data ->
        val messages = mutableListOf<String>()
        repeat(NUMBER_MESSAGES_PER_CHAT) { index ->
            val userMessage = if (index == FIRST_MESSAGE_INDEX) "first message" else data.first()
            val assistantMessage = if (index == LAST_MESSAGE_INDEX) "last message" else data.last()
            messages.add("Message $userMessage")
            messages.add("Message $assistantMessage")
        }
        return@let messages.toList()
    }
).onFailure { Chat(0, "empty") }

class DroidMentorApplication : Application(), DependenciesContainer {
    override val credentialsRepository: CredentialsRepository by lazy {
        DataStoreCredentialsRepository(store = dataStore)
    }
    override val chatRepository: ChatRepository by lazy {
        FakeChatRepository(initialChats = createInitialChats())
    }
}
