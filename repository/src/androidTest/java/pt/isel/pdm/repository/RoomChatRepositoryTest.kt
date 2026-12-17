package pt.isel.pdm.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import pt.isel.pdm.core.Chat
import pt.isel.pdm.repository.chat.ChatDatabase
import pt.isel.pdm.repository.chat.RoomChatRepository
import pt.isel.pdm.utils.Either

@RunWith(AndroidJUnit4::class)
class RoomChatRepositoryTest {
    private lateinit var database: ChatDatabase
    private lateinit var repository: RoomChatRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ChatDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomChatRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun savesAndRestoresChatAndMessages() = runBlocking {
        val original = chat(10, "Persisted chat", "question", "answer")

        assertTrue(repository.saveChat(original).isSuccess)
        assertEquals(original, repository.getChatById(10).getOrThrow())
        assertEquals(listOf(original), repository.chats.first())
    }

    @Test
    fun createsChatsWithUniqueIdsAndPagesResults() = runBlocking {
        val first = repository.createChat("First").getOrThrow()
        val second = repository.createChat("Second").getOrThrow()

        assertEquals(1, first.id)
        assertEquals(2, second.id)
        assertEquals(listOf(second), repository.getChatsPaged(0, 1).getOrThrow())
        assertEquals(listOf(first), repository.getChatsPaged(1, 1).getOrThrow())
        assertEquals(listOf(first), repository.getChatsPagedFlow(1, 1).first())
    }

    @Test
    fun removingChatAlsoRemovesItFromObservedChats() = runBlocking {
        repository.saveChat(chat(3, "To remove", "question", "answer")).getOrThrow()

        repository.removeChat(3).getOrThrow()

        assertTrue(repository.chats.first().isEmpty())
        assertTrue(repository.getChatById(3).isFailure)
    }

    @Test
    fun removingMessagesInCascadeDeletesTheSelectedMessageAndEverythingAfterIt() = runBlocking {
        val original =
            chat(10, "Persisted chat", "question", "answer", "next question", "next answer")
        repository.saveChat(original).getOrThrow()

        repository.removeMessagesCascade(chatId = 10, position = 2).getOrThrow()

        assertEquals(
            chat(10, "Persisted chat", "question", "answer"),
            repository.getChatById(10).getOrThrow()
        )
    }

    private fun chat(id: Int, title: String, vararg messages: String): Chat =
        when (val restored = Chat.restore(id, title, messages.toList())) {
            is Either.Success -> restored.value
            is Either.Failure -> error("Invalid test chat: ${restored.value}")
        }
}
