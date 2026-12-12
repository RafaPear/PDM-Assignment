package pt.isel.pdm.core

import pt.isel.pdm.core.ChatError.EmptyMessage
import pt.isel.pdm.utils.assertFailure
import pt.isel.pdm.utils.assertSuccess
import kotlin.test.Test
import kotlin.test.assertEquals

class MessageTests {
    @Test
    fun edit_user_message_returns_empty_message_error_when_content_is_blank() {
        val messageUser = Message.MessageUser(
            content = "Hello",
            chatId = 1
        )
        messageUser.edit("")
            .assertFailure(EmptyMessage)
        messageUser.edit("   ")
            .assertFailure(EmptyMessage)
    }

    @Test
    fun edit_user_message_returns_success_with_updated_content_when_valid() {
        val messageUser = Message.MessageUser(
            content = "Hello",
            chatId = 1
        )
        messageUser.edit("New content")
            .assertSuccess { updatedMessage ->
                assertEquals("New content", updatedMessage.content)
                assertEquals(messageUser.chatId, updatedMessage.chatId)
            }
    }
}
