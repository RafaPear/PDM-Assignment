package pt.isel.pdm.core

import pt.isel.pdm.core.ChatError.EmptyMessage
import pt.isel.pdm.utils.NonSuccess
import pt.isel.pdm.utils.Success
import kotlin.test.Test
import kotlin.test.assertTrue

class MessageTests {
    @Test
    fun edit_user_message_returns_empty_message_error_when_content_is_blank() {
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
    fun edit_user_message_returns_success_with_updated_content_when_valid() {
        val messageUser = Message.MessageUser(
            content = "Hello",
            chatId = 1
        )
        val result = messageUser.edit("New content")
        assertTrue(result is Success<Message.MessageUser>)
    }
}
