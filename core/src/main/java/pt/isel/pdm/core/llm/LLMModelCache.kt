package pt.isel.pdm.core.llm

/**
 * A cache for known LLM models to avoid unnecessary API calls.
 *
 * The cache is considered valid for a certain duration (1 hour) after the last update.
 * If the cache is invalid, it should be updated by fetching the list of models from the LLM provider.
 */
internal class LLMModelCache {
    private data class Snapshot(val models: List<LLMModel>, val updatedAt: Long)

    @Volatile
    private var snapshot: Snapshot? = null

    /**
     * Retrieves the list of known models from the cache if the cache is valid.
     *
     * @return Either a list of known models if the cache is valid, or an error if the cache is invalid.
     */
    fun getModels(): List<LLMModel> = if (isValid()) snapshot?.models.orEmpty()
    else error("Cache is invalid. Please update the cache before retrieving models.")

    /**
     * Checks if the cache of known models is valid based on the last update timestamp.
     *
     * @return true if the cache is valid, false otherwise.
     */
    fun isValid(): Boolean {
        val current = snapshot ?: return false
        return (System.currentTimeMillis() - current.updatedAt) < CACHE_DURATION_MS
    }

    /**
     * Sets the cache of known models and updates the last update timestamp.
     *
     * @param models The list of known models to set in the cache.
     */
    fun setModels(models: List<LLMModel>) {
        snapshot = Snapshot(models.toList(), System.currentTimeMillis())
    }

    fun removeModel(model: LLMModel) {
        val current = snapshot ?: return
        snapshot = Snapshot(current.models.filterNot { it == model }, current.updatedAt)
    }

    private companion object {
        const val CACHE_DURATION_MS = 60 * 60 * 1000L
    }
}
