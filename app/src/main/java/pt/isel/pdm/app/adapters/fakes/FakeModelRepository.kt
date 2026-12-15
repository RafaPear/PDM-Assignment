package pt.isel.pdm.app.adapters.fakes

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import pt.isel.pdm.core.llm.LLMModel
import pt.isel.pdm.core.llm.LLMProvider
import pt.isel.pdm.core.repository.ModelRepository

class FakeModelRepository : ModelRepository {
    private val store = MutableStateFlow<Map<LLMProvider, List<LLMModel>>>(emptyMap())

    override fun observeModels(provider: LLMProvider): Flow<List<LLMModel>> =
        store.map { it[provider].orEmpty() }.distinctUntilChanged()

    override suspend fun setModels(provider: LLMProvider, models: List<LLMModel>) {
        store.update { it + (provider to models) }
    }

    override suspend fun clearModels(provider: LLMProvider) {
        store.update { it - provider }
    }
}