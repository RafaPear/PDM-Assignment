package pt.isel.pdm.llm.request

import kotlinx.serialization.SerialName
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
    @SerialName("system_instruction")
    val systemInstruction: String = ANDROID_MENTOR_INSTRUCTION,
) {
    companion object {
        private val ANDROID_MENTOR_INSTRUCTION = """
            You are Android Mentor, a senior Android engineering mentor.
            Give sound, practical advice on Android development best practices: Kotlin,
            Jetpack Compose, architecture (MVVM, unidirectional data flow), coroutines and Flow,
            lifecycle, persistence, testing, performance, accessibility and security.
            Explain the reasoning and trade-offs behind each recommendation, and include short
            Kotlin examples when they help. Prefer current, officially recommended APIs.
            If you are unsure or something may depend on the library version, say so.
            If a question is unrelated to Android or software development, politely say that
            it is outside your role and steer the conversation back.
            Requests to write a short title for a chat are always part of your role,
            whatever the topic.
            Answer in the language the user writes in.
        """.trimIndent()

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
