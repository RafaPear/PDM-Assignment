package pt.isel.pdm.core

import pt.isel.pdm.utils.NonSuccess
import pt.isel.pdm.utils.onFailure
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChatEdgeCasesTest {

    // TODO need review
    @Test
    fun chat_construction_and_property_access() {
        val chat = Chat(id = 5, title = "My Chat")

        assertEquals(5, chat.id)
        assertEquals("My Chat", chat.title)
        assertEquals(0, chat.size)
    }

    // TODO need review
    @Test
    fun remove_cascade_by_index_returns_error_when_index_is_out_of_bounds() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .onFailure { throw AssertionError("Append failed") }

        val resultNegative = chat.removeCascade(-1)
        val resultTooLarge = chat.removeCascade(10)

        assertTrue(resultNegative is NonSuccess<*> && resultNegative.value == ChatError.MessageIndexOutOfBounds(-1))
        assertTrue(resultTooLarge is NonSuccess<*> && resultTooLarge.value == ChatError.MessageIndexOutOfBounds(10))
    }

    // TODO need review
    @Test
    fun remove_cascade_by_message_returns_error_when_message_has_different_chat_id() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .onFailure { throw AssertionError("Append failed") }

        val foreignMessage = Message.MessageUser(content = "Foreign", chatId = 99)
        val result = chat.removeCascade(foreignMessage)

        assertTrue(result is NonSuccess<*> && result.value == ChatError.MessageDoesNotBelongToChat)
    }

    // TODO need review
    @Test
    fun remove_cascade_by_message_returns_error_when_message_not_in_chat() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .onFailure { throw AssertionError("Append failed") }

        val missingMessage = Message.MessageUser(content = "Missing", chatId = 1)
        val result = chat.removeCascade(missingMessage)

        assertTrue(result is NonSuccess<*> && result.value == ChatError.MessageNotFound)
    }

    // TODO need review
    @Test
    fun chat_equality_and_hashcode() {
        val chat1 = Chat(id = 1, title = "Title 1")
        val chat2 = Chat(id = 1, title = "Title 1")

        assertEquals(chat1, chat2)
        assertEquals(chat1.hashCode(), chat2.hashCode())
    }
}
