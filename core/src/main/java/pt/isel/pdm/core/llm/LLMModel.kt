package pt.isel.pdm.core.llm

import pt.isel.pdm.utils.failure
import pt.isel.pdm.utils.onFailure
import pt.isel.pdm.utils.success

/**
 * Represents a model of a LLM provider.
 *
 * @property provider the provider of the model
 * @property name the name of the model
 * @property displayName the display name of the model
 */
data class LLMModel(
    val provider: LLMProvider,
    val name: String,
    val displayName: String,
) {
    constructor(provider: LLMProvider, model: String) : this(
        provider = provider,
        name = model,
        displayName = model,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is LLMModel) return false

        if (provider != other.provider) return false
        if (name != other.name) return false

        return true
    }

    override fun hashCode(): Int {
        var result = provider.hashCode()
        result = 31 * result + name.hashCode()
        return result
    }

    companion object {

        /**
         * Creates a [LLMModel] from a string representation.
         *
         * The string representation should be in the format "provider:model".
         *
         * @param value the string representation of the model
         * @return the [LLMModel] if the string is valid, or null otherwise
         */
        fun fromString(value: String): LLMResult<LLMModel> {
            val parts = value.split(":", limit = 2)
            if (parts.size != 2) return failure(LLMError.InvalidModel)

            val provider = LLMProvider
                .fromString(parts[0])
                .onFailure { return failure(it) }

            val model = parts[1]
            return success(LLMModel(provider, model))
        }

        val emptyModel = LLMModel(
            provider = LLMProvider.EMPTY,
            name = "No Model",
            displayName = "No Model",
        )
    }
}
