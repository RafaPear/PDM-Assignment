package pt.isel.pdm.llm.request

import kotlinx.serialization.Serializable
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message

@Serializable
internal data class GeminiMessageRequest(
    val contents: List<GeminiContent>,
) {
    companion object {
        fun from(prompt: Message, context: Chat?): GeminiMessageRequest =
            GeminiMessageRequest(
                contents = (context?.toList().orEmpty() + prompt).map { message ->
                    GeminiContent(
                        role = if (message is Message.MessageUser) "user" else "model",
                        parts = listOf(GeminiPart(message.content)),
                    )
                },
            )
    }
}

@Serializable
internal data class GeminiContent(
    val role: String,
    val parts: List<GeminiPart>,
)

@Serializable
internal data class GeminiPart(
    val text: String,
)
