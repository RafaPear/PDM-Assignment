package pt.isel.pdm.repository.chat

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
internal data class ChatEntity(
    @PrimaryKey val id: Int,
    val title: String,
)

@Entity(
    tableName = "chat_messages",
    primaryKeys = ["chatId", "position"],
    foreignKeys = [
        ForeignKey(
            entity = ChatEntity::class,
            parentColumns = ["id"],
            childColumns = ["chatId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
internal data class ChatMessageEntity(
    val chatId: Int,
    val position: Int,
    val sender: String,
    val content: String,
)
