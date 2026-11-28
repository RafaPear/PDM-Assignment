package pt.isel.pdm.core

import pt.isel.pdm.utils.NonSuccess
import pt.isel.pdm.utils.Success
import pt.isel.pdm.utils.fold
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChatTests {

    // -------------------------------------------------------------------------
    // appendUserMessage
    // -------------------------------------------------------------------------

    @Test
    fun append_user_message_returns_empty_message_error_when_message_is_blank() {
        val chat = Chat(id = 1, title = "Test Chat")
        val result = chat.appendUserMessage("   ")
        val result2 = chat.appendUserMessage("")

        assertTrue(result is NonSuccess && result.value == ChatError.EmptyMessage)
        assertTrue(result2 is NonSuccess && result2.value == ChatError.EmptyMessage)
    }

    @Test
    fun append_user_message_returns_invalid_message_order_when_preceding_message_is_from_user() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.appendUserMessage("How are you?")

        assertTrue(result is NonSuccess && result.value == ChatError.InvalidMessageOrder)
    }

    @Test
    fun append_user_message_returns_new_chat_with_appended_message_when_preceding_message_is_from_assistant() {
        val expectedContent = "How are you?"
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })
            .appendAssistantMessage("Hi there!")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.appendUserMessage(expectedContent)

        assertTrue(result is Success)
        val newChat = result.value
        assertEquals(3, newChat.size)
        assertEquals(expectedContent, newChat.last().content)
        assertTrue(newChat.last() is Message.MessageUser)
    }

    @Test
    fun append_user_message_returns_new_chat_with_appended_message_when_chat_is_empty() {
        val expectedContent = "Hello"
        val chat = Chat(id = 1, title = "Test Chat")

        val result = chat.appendUserMessage(expectedContent)

        assertTrue(result is Success)
        val newChat = result.value
        assertEquals(1, newChat.size)
        assertEquals(expectedContent, newChat.last().content)
        assertTrue(newChat.last() is Message.MessageUser)
    }

    // -------------------------------------------------------------------------
    // appendAssistantMessage
    // -------------------------------------------------------------------------

    @Test
    fun append_assistant_message_returns_empty_message_error_when_message_is_blank() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.appendAssistantMessage("   ")
        val result2 = chat.appendAssistantMessage("")

        assertTrue(result is NonSuccess && result.value == ChatError.EmptyMessage)
        assertTrue(result2 is NonSuccess && result2.value == ChatError.EmptyMessage)
    }

    @Test
    fun append_assistant_message_returns_invalid_message_order_when_chat_is_empty() {
        val chat = Chat(id = 1, title = "Test Chat")

        val result = chat.appendAssistantMessage("Hi there!")

        assertTrue(result is NonSuccess && result.value == ChatError.InvalidMessageOrder)
    }

    @Test
    fun append_assistant_message_returns_invalid_message_order_when_preceding_message_is_from_assistant() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })
            .appendAssistantMessage("Hi there!")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.appendAssistantMessage("Another assistant message")

        assertTrue(result is NonSuccess && result.value == ChatError.InvalidMessageOrder)
    }

    @Test
    fun append_assistant_message_returns_new_chat_with_appended_message_when_preceding_message_is_from_user() {
        val expectedContent = "I am an assistant"
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.appendAssistantMessage(expectedContent)

        assertTrue(result is Success)
        val newChat = result.value
        assertEquals(2, newChat.size)
        assertEquals(expectedContent, newChat.last().content)
        assertTrue(newChat.last() is Message.MessageAssistant)
    }

    // -------------------------------------------------------------------------
    // edit by MessageUser
    // -------------------------------------------------------------------------

    @Test
    fun edit_user_message_returns_empty_message_error_when_new_content_is_blank() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })
        val userMsg = chat.last() as Message.MessageUser

        val result = chat.edit(userMsg, "")

        assertTrue(result is NonSuccess && result.value == ChatError.EmptyMessage)
    }

    @Test
    fun edit_user_message_returns_message_does_not_belong_to_chat_error_when_message_has_different_chat_id() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val foreignMessage = Message.MessageUser(content = "Hello", chatId = 999)

        val result = chat.edit(foreignMessage, "New content")

        assertTrue(result is NonSuccess && result.value == ChatError.MessageDoesNotBelongToChat)
    }

    @Test
    fun edit_user_message_returns_message_not_found_error_when_message_is_not_in_chat() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })
        val userMsg = chat.last() as Message.MessageUser

        val result = chat.edit(userMsg.copy(content = "another content"), "new content")

        assertTrue(result is NonSuccess && result.value == ChatError.MessageNotFound)
    }

    @Test
    fun edit_user_message_returns_new_chat_with_edited_message_and_discards_subsequent_messages() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Original User 1")
            .fold({ throw AssertionError("Unexpected failure") }, { it })
            .appendAssistantMessage("Assistant 1")
            .fold({ throw AssertionError("Unexpected failure") }, { it })
            .appendUserMessage("User 2")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val firstUserMsg = chat.first() as Message.MessageUser
        val result = chat.edit(firstUserMsg, "Edited User 1")

        assertTrue(result is Success)
        val updatedChat = result.value
        assertEquals(1, updatedChat.size)
        assertEquals("Edited User 1", updatedChat.last().content)
    }

    // -------------------------------------------------------------------------
    // edit by index
    // -------------------------------------------------------------------------

    @Test
    fun edit_by_index_returns_message_index_out_of_bounds_error_when_index_is_negative() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.edit(-1, "New content")

        assertTrue(result is NonSuccess && result.value == ChatError.MessageIndexOutOfBounds(-1))
    }

    @Test
    fun edit_by_index_returns_message_index_out_of_bounds_error_when_index_is_greater_than_or_equal_to_size() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.edit(1, "New content")

        assertTrue(result is NonSuccess && result.value == ChatError.MessageIndexOutOfBounds(1))
    }

    @Test
    fun edit_by_index_returns_not_user_message_error_when_message_at_index_is_from_assistant() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })
            .appendAssistantMessage("Hi!")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.edit(1, "Try edit assistant message")

        assertTrue(result is NonSuccess && result.value == ChatError.NotUserMessage(1))
    }

    @Test
    fun edit_by_index_returns_empty_message_error_when_new_content_is_blank() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.edit(0, "   ")

        assertTrue(result is NonSuccess && result.value == ChatError.EmptyMessage)
    }

    @Test
    fun edit_by_index_returns_new_chat_with_edited_message_and_discards_subsequent_messages() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("User 1")
            .fold({ throw AssertionError("Unexpected failure") }, { it })
            .appendAssistantMessage("Assistant 1")
            .fold({ throw AssertionError("Unexpected failure") }, { it })
            .appendUserMessage("User 2")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.edit(0, "User 1 edited")

        assertTrue(result is Success)
        val updatedChat = result.value
        assertEquals(1, updatedChat.size)
        assertEquals("User 1 edited", updatedChat.last().content)
    }

    // -------------------------------------------------------------------------
    // restore
    // -------------------------------------------------------------------------

    @Test
    fun restore_returns_empty_chat_when_history_is_empty() {
        val result = Chat.restore(id = 1, title = "Test Chat", history = emptyList())

        assertTrue(result is Success)
        val restoredChat = result.value
        assertEquals(0, restoredChat.size)
    }

    @Test
    fun restore_returns_chat_with_restored_messages_when_history_is_valid() {
        val history = listOf("Hello", "Hi there!", "How can you help?", "I can answer questions.")

        val result = Chat.restore(id = 1, title = "Test Chat", history = history)

        assertTrue(result is Success)
        val restoredChat = result.value
        assertEquals(history.size, restoredChat.size)

        restoredChat.forEachIndexed { index, message ->
            assertEquals(history[index], message.content)
        }
    }

    @Test
    fun restore_alternates_user_and_assistant_messages_for_each_item_in_history() {
        val history = listOf("First message", "Second message")

        val result = Chat.restore(id = 1, title = "Test Chat", history = history)

        assertTrue(result is Success)
        val messages = result.value.toList()
        assertTrue(messages[0] is Message.MessageUser)
        assertTrue(messages[1] is Message.MessageAssistant)
    }

    @Test
    fun restore_returns_empty_message_error_when_history_contains_blank_message() {
        val history = listOf("User 1", "  ")

        val result = Chat.restore(id = 1, title = "Test Chat", history = history)

        assertTrue(result is NonSuccess && result.value == ChatError.EmptyMessage)
    }

    // -------------------------------------------------------------------------
    // iterator
    // -------------------------------------------------------------------------

    @Test
    fun chat_iterator_yields_all_messages_in_order() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Msg 1")
            .fold({ throw AssertionError("Unexpected failure") }, { it })
            .appendAssistantMessage("Msg 2")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val messages = chat.toList()

        assertEquals(2, messages.size)
        assertEquals("Msg 1", messages[0].content)
        assertEquals("Msg 2", messages[1].content)
    }

    // -------------------------------------------------------------------------
    // removeCascade
    // -------------------------------------------------------------------------

    @Test
    fun remove_cascade_by_message_removes_target_message_and_all_subsequent_messages() {
        val chat = Chat.restore(1, "Test", listOf("Msg 1", "Msg 2", "Msg 3", "Msg 4"))
            .fold({ throw AssertionError("Restore failed") }, { it })

        val msg3 = chat.toList()[2]
        val result =
            chat.removeCascade(msg3).fold({ throw AssertionError("removeCascade failed") }, { it })

        assertEquals(2, result.size)
        assertEquals("Msg 1", result.toList()[0].content)
        assertEquals("Msg 2", result.toList()[1].content)
    }

    @Test
    fun remove_cascade_by_index_removes_target_message_and_all_subsequent_messages() {
        val chat = Chat.restore(1, "Test", listOf("Msg 1", "Msg 2", "Msg 3", "Msg 4"))
            .fold({ throw AssertionError("Restore failed") }, { it })

        val result =
            chat.removeCascade(2).fold({ throw AssertionError("removeCascade failed") }, { it })

        assertEquals(2, result.size)
        assertEquals("Msg 1", result.toList()[0].content)
        assertEquals("Msg 2", result.toList()[1].content)
    }
}
