package pt.isel.pdm.core.llm

import pt.isel.pdm.utils.failure
import pt.isel.pdm.utils.success

/**
 * Represents a provider of LLM models.
 */
enum class LLMProvider(val simpleName: String) {
    GEMINI("Gemini"),
    OPENAI("OpenAI"),
    GROQ("Groq"),

    EMPTY("No Provider")
    ;

    companion object {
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
                "openai" -> OPENAI
                "groq" -> GROQ
                else -> return failure(LLMError.InvalidProvider)
            }

            return success(value)
        }
    }
}
