package pt.isel.pdm.core.llm

import pt.isel.pdm.core.Message
import pt.isel.pdm.utils.failure
import pt.isel.pdm.utils.success

object LLMDomain {

    /**
     * Checks if the sender of the message is valid for sending to the LLM provider.
     * If the sender is ASSISTANT, it throws an error.
     * This is because only user messages can be sent to the LLM provider.
     */
    fun checkSender(message: Message) {
        if (message !is Message.MessageUser)
            error("LLMClient received an assistant message, which is not allowed. Only user messages can be sent to the LLM provider.")
    }

    fun buildAssistantMessage(prompt: Message, answer: String): LLMResult<Message> {
        if (answer.isBlank()) return failure(LLMError.EmptyResponse)
        return success(Message.MessageAssistant(content = answer, chatId = prompt.chatId))
    }
}
