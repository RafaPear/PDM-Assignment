package pt.isel.core

import pt.isel.pdm.core.ChatError.EmptyMessage
import pt.isel.pdm.core.Message
import pt.isel.pdm.core.NonSuccess
import pt.isel.pdm.core.Success
import kotlin.test.Test
import kotlin.test.assertTrue

class MessageTests {
    @Test
    fun `edit a MessageUser should return ChatError if the message is empty`() {
        val messageUser = Message.MessageUser(
            content = "Hello",
            chatId = 1
        )
        val result = messageUser.edit("")
        val result2 = messageUser.edit("   ")

        assertTrue(result is NonSuccess && result.value == EmptyMessage)
        assertTrue(result2 is NonSuccess && result2.value == EmptyMessage)
    }

    @Test
    fun `edit a MessageUser should return success if the message is not empty`() {
        val messageUser = Message.MessageUser(
            content = "Hello",
            chatId = 1
        )
        val result = messageUser.edit("New content")
        assertTrue(result is Success<Message.MessageUser>)
    }
}
