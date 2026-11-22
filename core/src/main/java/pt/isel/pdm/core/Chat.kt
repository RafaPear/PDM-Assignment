package pt.isel.pdm.core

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

/**
 * Immutable conversation between the user and the assistant.
 *
 * Every operation ([appendUserMessage], [appendAssistantMessage], [edit]) returns a new [Chat]; the original is never modified.
 * Messages can only be created through a chat, which guarantees that every
 * message belongs to it ([Message.chatId] == [id]).
 *
 * Invariants:
 * - messages start with user and strictly alternate USER/ASSISTANT;
 * - message content is never blank.
 *
 * To create an empty chat, use the public constructor.
 * To create a chat with pre-selected messages (for example, when loading a
 * conversation from the database), use [restore], which rebuilds the history
 * message by message and re-validates the invariants.
 *
 * @constructor Private: builds a chat from an existing message list. Used to
 * produce new immutable instances. Outside this module, use the public constructor
 * (empty chat) or [Chat.restore] (chat with pre-selected messages).
 */
// @ConsistentCopyVisibility makes the generated copy() (and componentN) follow the
// visibility of the constructor
@ConsistentCopyVisibility
data class Chat private constructor(
    val id: Int,
    val title: String,
    private val messages: List<Message> = emptyList(),
) : Iterable<Message> {

    // Public constructor: the only way to create a chat from outside, always empty (so always valid).
    constructor(id: Int, title: String) : this(id, title, emptyList())

    val size: Int
        get() = messages.size

    /**
     * Appends a user message to the end of this chat.
     * Fails if the content is blank or if the sender breaks the
     * USER/ASSISTANT alternation.
     */
    fun appendUserMessage(message: String): ChatResult {
        // Invariant: content is never blank.
        if (message.isBlank()) return failure(ChatError.EmptyMessage)

        // A user message is only allowed on an empty chat or right after an assistant message.
        if (messages.isNotEmpty() && messages.last() !is Message.MessageAssistant)
            return failure(ChatError.InvalidMessageOrder)

        // Immutability: build a new list and a new Chat, leaving `this` untouched.
        return success(
            copy(
                messages = messages + Message.MessageUser(
                    content = message,
                    chatId = id
                )
            )
        )
    }

    /**
     * Appends an assistant message to the end of this chat.
     * Fails if the content is blank or if the sender breaks the
     * USER/ASSISTANT alternation.
     */
    fun appendAssistantMessage(message: String): ChatResult {
        if (message.isBlank()) return failure(ChatError.EmptyMessage)

        // An assistant message can only follow a user message (so never on an empty chat).
        if (messages.isEmpty() || messages.last() !is Message.MessageUser)
            return failure(ChatError.InvalidMessageOrder)

        return success(
            copy(
                messages = messages + Message.MessageAssistant(
                    content = message,
                    chatId = id
                )
            )
        )
    }

    /**
     * Edits a user message and discards every message that follows it.
     *
     * Fails if the message does not belong to this chat or its new content is blank.
     */
    fun edit(
        message: Message.MessageUser,
        newContent: String,
    ): ChatResult {
        // The message was created by another chat.
        if (message.chatId != id) {
            return failure(ChatError.MessageDoesNotBelongToChat)
        }

        val editedMessage = when (val result = message.edit(newContent)) {
            is NonSuccess -> return result
            is Success -> result.value
        }

        val newMessages = messages.takeWhile { it != message }
        if (newMessages.isNotEmpty() && newMessages.last() == messages.last()) {
            // The message was not found in the chat.
            return failure(ChatError.MessageNotFound)
        }

        return success(copy(messages = newMessages + editedMessage))
    }

    /**
     * Edits the message at position [idx] (0-based), with the same effect as
     * the overload that takes the message itself.
     *
     * Fails if [idx] is out of bounds or the message is not from the user.
     */
    fun edit(idx: Int, newContent: String): ChatResult {
        val message = messages.getOrNull(idx)
            ?: return failure(ChatError.MessageIndexOutOfBounds(idx))

        if (message !is Message.MessageUser) {
            return failure(ChatError.NotUserMessage(idx))
        }

        return edit(message, newContent)
    }

    /**
     * Removes [message] and all messages that follow it from this chat in cascade (inclusive).
     *
     * Fails with [ChatError.MessageDoesNotBelongToChat] if [message] belongs to another chat,
     * or [ChatError.MessageNotFound] if it is not present in this chat history.
     */
    fun removeCascade(message: Message): ChatResult {
        if (message.chatId != id) {
            return failure(ChatError.MessageDoesNotBelongToChat)
        }

        if (message !in messages) {
            return failure(ChatError.MessageNotFound)
        }

        val newMessages = messages.takeWhile { it != message }
        return success(copy(messages = newMessages))
    }

    /**
     * Removes the message at position [idx] (0-based) and all messages that follow it in cascade (inclusive).
     *
     * Fails with [ChatError.MessageIndexOutOfBounds] if [idx] is out of bounds.
     */
    fun removeCascade(idx: Int): ChatResult {
        val message = messages.getOrNull(idx)
            ?: return failure(ChatError.MessageIndexOutOfBounds(idx))

        return removeCascade(message)
    }

    override fun iterator(): Iterator<Message> = messages.iterator()

    companion object {
        /**
         * Creates a chat with pre-selected messages, such as a persisted conversation.
         *
         * Messages are replayed in order through [appendUserMessage] and [appendAssistantMessage], so the
         * result fails with the same exception if the history is invalid (blank content
         * or broken USER/ASSISTANT alternation).
         *
         * @param history the messages as strings, starting with user, oldest first.
         */
        fun restore(
            id: Int,
            title: String,
            history: List<String>,
        ): ChatResult {
            var chat = Chat(id, title)
            // Position 0 is a user message, then it alternates.
            var isUser = true
            for (content in history) {
                // Re-validates every invariant by reusing the normal operations;
                // the first error aborts the whole restore.
                chat = if (isUser)
                    when (val result = chat.appendUserMessage(content)) {
                        is NonSuccess -> return failure(result.value)
                        is Success -> result.value
                    }
                else
                    when (val result = chat.appendAssistantMessage(content)) {
                        is NonSuccess -> return failure(result.value)
                        is Success -> result.value
                    }
                isUser = !isUser
            }
            return success(chat)
        }

        fun emptyChat(): Chat = Chat(id = 0, title = "")
    }
}