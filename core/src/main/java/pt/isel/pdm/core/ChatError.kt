package pt.isel.pdm.core

import pt.isel.pdm.utils.Either

sealed class ChatError(val message: String) {
    data object EmptyMessage :
        ChatError("Message content cannot be blank")

    data object MessageDoesNotBelongToChat :
        ChatError("The specified message does not belong to this chat")

    data object MessageNotFound :
        ChatError("The message was not found in this chat")

    data class MessageIndexOutOfBounds(val index: Int) :
        ChatError("Message index $index is out of bounds")

    data class NotUserMessage(val index: Int) :
        ChatError("Only user messages can be edited, but message at index $index is an assistant message")

    data object InvalidMessageOrder :
        ChatError("Invalid message order: messages must strictly alternate between user and assistant")
}

typealias ChatResult = Either<ChatError, Chat>
