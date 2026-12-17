package pt.isel.pdm.repository.chat

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import pt.isel.pdm.repository.models.ModelDao
import pt.isel.pdm.repository.models.ModelEntity

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `llm_models` (
                `provider` TEXT NOT NULL,
                `name` TEXT NOT NULL,
                `displayName` TEXT NOT NULL,
                PRIMARY KEY(`provider`, `name`)
            )
            """.trimIndent()
        )
    }
}

@Database(
    entities = [ChatEntity::class, ChatMessageEntity::class, ModelEntity::class],
    version = 2,
    exportSchema = false,
)
internal abstract class ChatDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun modelDao(): ModelDao

    companion object {
        private const val DATABASE_NAME = "droid_mentor_chats.db"

        @Volatile
        private var INSTANCE: ChatDatabase? = null

        fun getInstance(context: Context): ChatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChatDatabase::class.java,
                    DATABASE_NAME,
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
