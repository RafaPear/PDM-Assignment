package pt.isel.core

import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.ChatError
import pt.isel.pdm.core.Message
import pt.isel.pdm.core.NonSuccess
import pt.isel.pdm.core.Success
import pt.isel.pdm.core.fold
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChatTests {

    // -------------------------------------------------------------------------
    // appendUserMessage
    // -------------------------------------------------------------------------

    @Test
    fun `appendUserMessage should return EmptyMessage when message is blank`() {
        val chat = Chat(id = 1, title = "Test Chat")
        val result = chat.appendUserMessage("   ")
        val result2 = chat.appendUserMessage("")

        assertTrue(result is NonSuccess && result.value == ChatError.EmptyMessage)
        assertTrue(result2 is NonSuccess && result2.value == ChatError.EmptyMessage)
    }

    @Test
    fun `appendUserMessage should return InvalidMessageOrder when preceding message is from user`() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.appendUserMessage("How are you?")

        assertTrue(result is NonSuccess && result.value == ChatError.InvalidMessageOrder)
    }

    @Test
    fun `appendUserMessage should return new Chat with appended message when preceding message is from assistant`() {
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
    fun `appendUserMessage should return new Chat with appended message when chat is empty`() {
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
    fun `appendAssistantMessage should return EmptyMessage when message is blank`() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.appendAssistantMessage("   ")
        val result2 = chat.appendAssistantMessage("")

        assertTrue(result is NonSuccess && result.value == ChatError.EmptyMessage)
        assertTrue(result2 is NonSuccess && result2.value == ChatError.EmptyMessage)
    }

    @Test
    fun `appendAssistantMessage should return InvalidMessageOrder when chat is empty`() {
        val chat = Chat(id = 1, title = "Test Chat")

        val result = chat.appendAssistantMessage("Hi there!")

        assertTrue(result is NonSuccess && result.value == ChatError.InvalidMessageOrder)
    }

    @Test
    fun `appendAssistantMessage should return InvalidMessageOrder when preceding message is from assistant`() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })
            .appendAssistantMessage("Hi there!")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.appendAssistantMessage("Another assistant message")

        assertTrue(result is NonSuccess && result.value == ChatError.InvalidMessageOrder)
    }

    @Test
    fun `appendAssistantMessage should return new Chat with appended message when preceding message is from user`() {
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
    fun `edit by message should return EmptyMessage when new content is blank`() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })
        val userMsg = chat.last() as Message.MessageUser

        val result = chat.edit(userMsg, "")

        assertTrue(result is NonSuccess && result.value == ChatError.EmptyMessage)
    }

    @Test
    fun `edit by message should return MessageDoesNotBelongToChat when message has different chatId`() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val foreignMessage = Message.MessageUser(content = "Hello", chatId = 999)

        val result = chat.edit(foreignMessage, "New content")

        assertTrue(result is NonSuccess && result.value == ChatError.MessageDoesNotBelongToChat)
    }

    @Test
    fun `edit bye message should return MessageNotFound when message is not in the chat`() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })
        val userMsg = chat.last() as Message.MessageUser

        val result = chat.edit(userMsg.copy(content = "another content"), "new content")

        assertTrue(result is NonSuccess && result.value == ChatError.MessageNotFound)
    }

    @Test
    fun `edit by message should return new Chat with edited message and discard subsequent messages when valid`() {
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
    fun `edit by index should return MessageIndexOutOfBounds when index is negative`() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.edit(-1, "New content")

        assertTrue(result is NonSuccess && result.value == ChatError.MessageIndexOutOfBounds(-1))
    }

    @Test
    fun `edit by index should return MessageIndexOutOfBounds when index is greater than or equal to size`() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.edit(1, "New content")

        assertTrue(result is NonSuccess && result.value == ChatError.MessageIndexOutOfBounds(1))
    }

    @Test
    fun `edit by index should return NotUserMessage when message at index is from assistant`() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })
            .appendAssistantMessage("Hi!")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.edit(1, "Try edit assistant message")

        assertTrue(result is NonSuccess && result.value == ChatError.NotUserMessage(1))
    }

    @Test
    fun `edit by index should return EmptyMessage when new content is blank`() {
        val chat = Chat(id = 1, title = "Test Chat")
            .appendUserMessage("Hello")
            .fold({ throw AssertionError("Unexpected failure") }, { it })

        val result = chat.edit(0, "   ")

        assertTrue(result is NonSuccess && result.value == ChatError.EmptyMessage)
    }

    @Test
    fun `edit by index should return new Chat with edited message and discard subsequent messages when valid`() {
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
    fun `restore should return empty Chat when history is empty`() {
        val result = Chat.restore(id = 1, title = "Test Chat", history = emptyList())

        assertTrue(result is Success)
        val restoredChat = result.value
        assertEquals(0, restoredChat.size)
    }

    @Test
    fun `restore should return Chat with restored messages when history is valid`() {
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
    fun `restore should alternate user and assistant messages for each item in history`() {
        val history = listOf("First message", "Second message")

        val result = Chat.restore(id = 1, title = "Test Chat", history = history)

        assertTrue(result is Success)
        val messages = result.value.toList()
        assertTrue(messages[0] is Message.MessageUser)
        assertTrue(messages[1] is Message.MessageAssistant)
    }

    @Test
    fun `restore should return EmptyMessage when history contains a blank message`() {
        val history = listOf("User 1", "  ")

        val result = Chat.restore(id = 1, title = "Test Chat", history = history)

        assertTrue(result is NonSuccess && result.value == ChatError.EmptyMessage)
    }

    // -------------------------------------------------------------------------
    // iterator
    // -------------------------------------------------------------------------

    @Test
    fun `chat iterator should yield all messages in order`() {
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
    fun `removeCascade by message should remove target message and all subsequent messages`() {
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
    fun `removeCascade by index should remove target message and all subsequent messages`() {
        val chat = Chat.restore(1, "Test", listOf("Msg 1", "Msg 2", "Msg 3", "Msg 4"))
            .fold({ throw AssertionError("Restore failed") }, { it })

        val result =
            chat.removeCascade(2).fold({ throw AssertionError("removeCascade failed") }, { it })

        assertEquals(2, result.size)
        assertEquals("Msg 1", result.toList()[0].content)
        assertEquals("Msg 2", result.toList()[1].content)
    }
}
