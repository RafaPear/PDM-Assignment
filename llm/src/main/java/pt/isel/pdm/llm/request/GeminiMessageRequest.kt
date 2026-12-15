package pt.isel.pdm.llm.request

import kotlinx.serialization.Serializable
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message
import pt.isel.pdm.core.llm.LLMModel

/** Gemini interaction request body built from the prompt and optional chat context. */
@Serializable
internal data class GeminiMessageRequest(
    val model: String,
    val input: List<GeminiInputRequest>,
    val store: Boolean = false,
) {
    companion object {
        /** Maps domain messages to Gemini's user/model input types and system instruction. */
        fun from(
            llmModel: LLMModel,
            prompt: Message.MessageUser,
            context: Chat?,
        ): GeminiMessageRequest {
            val messages = context?.toList().orEmpty() + prompt
            return GeminiMessageRequest(
                model = llmModel.name,
                input = messages
                    .map { message ->
                        GeminiInputRequest(
                            type =
                                when (message) {
                                    is Message.MessageUser -> "user_input"
                                    is Message.MessageAssistant -> "model_output"
                                },
                            content = listOf(GeminiContentRequest(message.content)),
                        )
                    },
            )
        }
    }
}

/** One user or model turn in Gemini's interaction input. */
@Serializable
internal data class GeminiInputRequest(
    val type: String,
    val content: List<GeminiContentRequest>,
)

/** Text content block sent to Gemini. */
@Serializable
internal data class GeminiContentRequest(
    val text: String,
    val type: String = "text",
)
