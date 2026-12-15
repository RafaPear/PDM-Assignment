package pt.isel.pdm.llm.response

import kotlinx.serialization.Serializable

/** Gemini model catalogue response. */
@kotlinx.serialization.Serializable
internal data class GeminiModelListResponse(
    val models: List<GeminiModelResponse>,
)

/** Model fields used by filtering, probing, and the model selector. */
@Serializable
internal data class GeminiModelResponse(
    val name: String,
    val supportedGenerationMethods: List<String>,
    val displayName: String,
)
