package pt.isel.pdm.repository.models

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
internal interface ModelDao {
    @Query("SELECT * FROM llm_models WHERE provider = :provider")
    fun observeModels(provider: String): Flow<List<ModelEntity>>

    @Query("DELETE FROM llm_models WHERE provider = :provider")
    suspend fun clearModels(provider: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveModels(models: List<ModelEntity>)

    @Transaction
    suspend fun replaceModels(provider: String, models: List<ModelEntity>) {
        clearModels(provider)
        if (models.isNotEmpty()) {
            saveModels(models)
        }
    }
}
