package pt.isel.pdm.repository.chat

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

internal data class ChatWithMessages(
    @Embedded val chat: ChatEntity,
    @Relation(parentColumn = "id", entityColumn = "chatId")
    val messages: List<ChatMessageEntity>,
)

@Dao
internal interface ChatDao {
    @Transaction
    @Query("SELECT * FROM chats ORDER BY id DESC")
    fun observeChats(): Flow<List<ChatWithMessages>>

    @Transaction
    @Query("SELECT * FROM chats ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun observeChatsPaged(limit: Int, offset: Int): Flow<List<ChatWithMessages>>

    @Transaction
    @Query("SELECT * FROM chats ORDER BY id DESC LIMIT :limit OFFSET :offset")
    suspend fun getChatsPaged(limit: Int, offset: Int): List<ChatWithMessages>

    @Transaction
    @Query("SELECT * FROM chats WHERE id = :id")
    suspend fun getChatById(id: Int): ChatWithMessages?

    @Query("SELECT MAX(id) FROM chats")
    suspend fun getMaxChatId(): Int?

    @Upsert
    suspend fun saveChat(chat: ChatEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMessages(messages: List<ChatMessageEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun saveMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE chatId = :chatId")
    suspend fun removeMessages(chatId: Int)

    @Query("DELETE FROM chat_messages WHERE chatId = :chatId AND position >= :position")
    suspend fun removeMessagesCascade(chatId: Int, position: Int): Int

    @Query("DELETE FROM chats WHERE id = :chatId")
    suspend fun removeChat(chatId: Int): Int
}
