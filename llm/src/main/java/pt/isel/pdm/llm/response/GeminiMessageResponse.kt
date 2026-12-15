package pt.isel.pdm.llm.response

import kotlinx.serialization.Serializable

/** Minimal Gemini interaction response fields consumed by the client. */
@Serializable
internal data class GeminiInteractionResponse(
    val status: String,
    val steps: List<GeminiStep> = emptyList(),
)

/** A Gemini interaction step and its content blocks. */
@Serializable
internal data class GeminiStep(
    val type: String,
    val content: List<GeminiContent> = emptyList(),
)

/** Content block returned by a Gemini interaction step. */
@Serializable
internal data class GeminiContent(
    val type: String,
    val text: String? = null,
)
