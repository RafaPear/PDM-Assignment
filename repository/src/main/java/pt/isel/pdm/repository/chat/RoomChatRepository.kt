package pt.isel.pdm.repository.chat

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message
import pt.isel.pdm.core.repository.ChatRepository
import pt.isel.pdm.utils.Either

class RoomChatRepository internal constructor(
    private val database: ChatDatabase,
) : ChatRepository {
    private val chatDao = database.chatDao()

    override val chats: Flow<List<Chat>> =
        chatDao.observeChats().map { rows -> rows.map { it.toDomain() } }

    override suspend fun createChat(title: String): Result<Chat> = result {
        database.withTransaction {
            val id = (chatDao.getMaxChatId() ?: 0) + 1
            Chat(id, title).also { chatDao.saveChat(ChatEntity(id, title)) }
        }
    }

    override suspend fun removeChat(id: Int): Result<Unit> = result {
        database.withTransaction {
            if (chatDao.removeChat(id) == 0) {
                throw NoSuchElementException("Chat $id not found")
            }
        }
    }

    override suspend fun saveChat(chat: Chat): Result<Unit> = result {
        database.withTransaction {
            chatDao.saveChat(ChatEntity(chat.id, chat.title))
            chatDao.removeMessages(chat.id)
            chatDao.saveMessages(chat.mapIndexed { position, message ->
                ChatMessageEntity(chat.id, position, message.sender(), message.content)
            })
        }
    }

    override suspend fun saveMessage(
        chatId: Int,
        position: Int,
        message: Message,
    ): Result<Unit> = result {
        chatDao.saveMessage(
            ChatMessageEntity(
                chatId = chatId,
                position = position,
                sender = message.sender(),
                content = message.content,
            )
        )
    }

    override suspend fun removeMessagesCascade(chatId: Int, position: Int): Result<Unit> = result {
        require(position >= 0) { "Message position cannot be negative" }
        database.withTransaction {
            if (chatDao.removeMessagesCascade(chatId, position) == 0) {
                throw NoSuchElementException(
                    "No messages found in chat $chatId at position $position or later"
                )
            }
        }
    }

    override suspend fun getChatById(id: Int): Result<Chat> = result {
        chatDao.getChatById(id)?.toDomain()
            ?: throw NoSuchElementException("Chat $id not found")
    }

    override suspend fun getChatsPaged(page: Int, pageSize: Int): Result<List<Chat>> = result {
        validatePage(page, pageSize)
        chatDao.getChatsPaged(pageSize, page * pageSize)
            .map { it.toDomain() }
    }

    override fun getChatsPagedFlow(page: Int, pageSize: Int): Flow<List<Chat>> {
        validatePage(page, pageSize)
        return chatDao.observeChatsPaged(pageSize, page * pageSize)
            .map { rows -> rows.map { it.toDomain() } }
    }

    private fun validatePage(page: Int, pageSize: Int) {
        require(page >= 0) { "Page index cannot be negative" }
        require(pageSize > 0) { "Page size must be greater than zero" }
        require(page <= Int.MAX_VALUE / pageSize) { "Page offset is too large" }
    }

    private fun ChatWithMessages.toDomain(): Chat {
        val orderedMessages = messages.sortedBy { it.position }
        orderedMessages.forEachIndexed { index, message ->
            val expectedSender = if (index % 2 == 0) USER_SENDER else ASSISTANT_SENDER
            check(message.sender == expectedSender) {
                "Chat ${chat.id} contains an invalid sender at message $index"
            }
        }
        val result = Chat.restore(chat.id, chat.title, orderedMessages.map { it.content })
        return when (result) {
            is Either.Success -> result.value
            is Either.Failure -> error("Chat ${chat.id} contains invalid persisted messages: ${result.value}")
        }
    }

    private fun Message.sender(): String = when (this) {
        is Message.MessageUser -> USER_SENDER
        is Message.MessageAssistant -> ASSISTANT_SENDER
    }

    private suspend fun <T> result(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (exception: Exception) {
            Result.failure(exception)
        }

    companion object {
        private const val USER_SENDER = "user"
        private const val ASSISTANT_SENDER = "assistant"

        fun create(context: Context): RoomChatRepository {
            return RoomChatRepository(ChatDatabase.getInstance(context))
        }
    }
}
