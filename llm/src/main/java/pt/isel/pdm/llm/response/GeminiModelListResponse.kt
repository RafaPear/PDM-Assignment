package pt.isel.pdm.llm.response

import kotlinx.serialization.Serializable

@Serializable
internal data class GeminiModelListResponse(
    val models: List<GeminiModelResponse> = emptyList(),
    val nextPageToken: String? = null,
)

@Serializable
internal data class GeminiModelResponse(
    val name: String,
    val supportedGenerationMethods: List<String> = emptyList(),
    val displayName: String = name,
)
