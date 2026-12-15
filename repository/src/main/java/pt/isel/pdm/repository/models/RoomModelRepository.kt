package pt.isel.pdm.repository.models

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pt.isel.pdm.core.llm.LLMModel
import pt.isel.pdm.core.llm.LLMProvider
import pt.isel.pdm.core.repository.ModelRepository
import pt.isel.pdm.repository.chat.ChatDatabase

class RoomModelRepository internal constructor(
    database: ChatDatabase,
) : ModelRepository {
    private val modelDao = database.modelDao()

    override fun observeModels(provider: LLMProvider): Flow<List<LLMModel>> =
        modelDao.observeModels(provider.name).map { entities ->
            entities.map { entity ->
                LLMModel(
                    provider = provider,
                    name = entity.name,
                    displayName = entity.displayName,
                )
            }
        }

    override suspend fun setModels(provider: LLMProvider, models: List<LLMModel>) {
        val entities = models.map {
            ModelEntity(
                provider = provider.name,
                name = it.name,
                displayName = it.displayName,
            )
        }
        modelDao.replaceModels(provider.name, entities)
    }

    override suspend fun clearModels(provider: LLMProvider) {
        modelDao.clearModels(provider.name)
    }

    companion object {
        private const val DATABASE_NAME = "droid_mentor_chats.db"

        fun create(context: Context): RoomModelRepository {
            val database = Room.databaseBuilder(
                context.applicationContext,
                ChatDatabase::class.java,
                DATABASE_NAME,
            ).fallbackToDestructiveMigration().build()
            return RoomModelRepository(database)
        }
    }
}
