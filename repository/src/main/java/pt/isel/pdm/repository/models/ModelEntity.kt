package pt.isel.pdm.repository.models

import androidx.room.Entity

@Entity(
    tableName = "llm_models",
    primaryKeys = ["provider", "name"],
)
internal data class ModelEntity(
    val provider: String,
    val name: String,
    val displayName: String,
)
