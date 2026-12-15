package pt.isel.pdm.repository.chat

import androidx.room.Database
import androidx.room.RoomDatabase
import pt.isel.pdm.repository.models.ModelDao
import pt.isel.pdm.repository.models.ModelEntity

@Database(
    entities = [ChatEntity::class, ChatMessageEntity::class, ModelEntity::class],
    version = 2,
    exportSchema = false,
)
internal abstract class ChatDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun modelDao(): ModelDao
}
