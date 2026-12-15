package pt.isel.pdm.core.llm

import pt.isel.pdm.utils.failure
import pt.isel.pdm.utils.success

/**
 * Represents a provider of LLM models.
 */
enum class LLMProvider(val simpleName: String) {
    GEMINI("Gemini"),
    EMPTY("No Provider")
    ;

    companion object {
        val available = entries.filter { it != EMPTY }

        /**
         * The default LLM provider.
         */
        val default = GEMINI

        /**
         * Returns the [LLMProvider] corresponding to the given [provider] string.
         *
         * @param provider the provider string
         * @return the corresponding [LLMProvider]
         * @throws IllegalArgumentException if the provider is not recognized
         */
        fun fromString(provider: String): LLMResult<LLMProvider> {
            val value = when (provider.lowercase()) {
                "gemini" -> GEMINI
                else -> return failure(LLMError.InvalidProvider)
            }

            return success(value)
        }

    }
}
