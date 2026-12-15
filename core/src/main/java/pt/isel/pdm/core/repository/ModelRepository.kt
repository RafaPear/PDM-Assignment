package pt.isel.pdm.core.repository

import kotlinx.coroutines.flow.Flow
import pt.isel.pdm.core.llm.LLMModel
import pt.isel.pdm.core.llm.LLMProvider

interface ModelRepository {
    /** Emite a lista de modelos guardados para [provider] sempre que ela muda. */
    fun observeModels(provider: LLMProvider): Flow<List<LLMModel>>

    suspend fun setModels(provider: LLMProvider, models: List<LLMModel>)

    suspend fun clearModels(provider: LLMProvider)
}