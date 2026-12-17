package pt.isel.pdm

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pt.isel.pdm.app.adapters.fakes.FakeChatRepository
import pt.isel.pdm.core.Chat
import pt.isel.pdm.utils.onFailure

@OptIn(ExperimentalCoroutinesApi::class)
class FakeChatRepositoryTest {

    // TODO need review
    @Test
    fun create_chat_adds_new_chat_with_incremental_id() = runTest {
        val repository = FakeChatRepository()

        val result1 = repository.createChat("First Chat")
        assertTrue(result1.isSuccess)
        val chat1 = result1.getOrThrow()
        assertEquals(1, chat1.id)
        assertEquals("First Chat", chat1.title)

        val result2 = repository.createChat("Second Chat")
        assertTrue(result2.isSuccess)
        val chat2 = result2.getOrThrow()
        assertEquals(2, chat2.id)
        assertEquals("Second Chat", chat2.title)

        assertEquals(2, repository.chats.value.size)
    }

    // TODO need review
    @Test
    fun remove_chat_returns_success_for_existing_id_and_failure_for_unknown_id() = runTest {
        val initialChat = Chat(id = 10, title = "Existing")
        val repository = FakeChatRepository(initialChats = listOf(initialChat))

        val removeSuccess = repository.removeChat(10)
        assertTrue(removeSuccess.isSuccess)
        assertEquals(0, repository.chats.value.size)

        val removeFailure = repository.removeChat(999)
        assertTrue(removeFailure.isFailure)
    }

    // TODO need review
    @Test
    fun save_chat_inserts_new_or_updates_existing_chat() = runTest {
        val repository = FakeChatRepository()

        val chat = Chat(id = 1, title = "Original Title")
        repository.saveChat(chat)
        assertEquals("Original Title", repository.getChatById(1).getOrNull()?.title)

        val updatedChat = Chat(id = 1, title = "Updated Title")
        repository.saveChat(updatedChat)
        assertEquals("Updated Title", repository.getChatById(1).getOrNull()?.title)
        assertEquals(1, repository.chats.value.size)
    }

    @Test
    fun save_message_appends_at_the_next_position() = runTest {
        val chat = Chat(id = 1, title = "Chat")
        val repository = FakeChatRepository(initialChats = listOf(chat))
        val firstExchange = chat.appendUserMessage("Hello").onFailure { error(it.toString()) }
        val userMessage = firstExchange.last()
        val assistantMessage = firstExchange.appendAssistantMessage("Hi")
            .onFailure { error(it.toString()) }
            .last()

        assertTrue(
            repository.saveMessage(
                chatId = 1,
                position = 0,
                message = userMessage
            ).isSuccess
        )
        assertTrue(
            repository.saveMessage(
                chatId = 1,
                position = 1,
                message = assistantMessage
            ).isSuccess
        )
        assertEquals(
            listOf("Hello", "Hi"),
            repository.getChatById(1).getOrThrow().map { it.content },
        )
    }

    // TODO need review
    @Test
    fun get_chats_paged_returns_correct_slice() = runTest {
        val chats = (1..15).map { Chat(id = it, title = "Chat $it") }
        val repository = FakeChatRepository(initialChats = chats)

        val page0 = repository.getChatsPaged(page = 0, pageSize = 10).getOrThrow()
        assertEquals(10, page0.size)
        assertEquals(1, page0.first().id)

        val page1 = repository.getChatsPaged(page = 1, pageSize = 10).getOrThrow()
        assertEquals(5, page1.size)
        assertEquals(11, page1.first().id)
    }
}
