package pt.isel.pdm.repository

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ChatEntity::class, ChatMessageEntity::class],
    version = 1,
    exportSchema = false,
)
internal abstract class ChatDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
}
