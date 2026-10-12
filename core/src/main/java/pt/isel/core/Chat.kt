package pt.isel.core

import pt.isel.core.Chat.Companion.restore
import kotlin.Result.Companion.failure
import kotlin.Result.Companion.success

/** The message content is empty or only whitespace. */
class EmptyMessageException(
    description: String = "Message content must not be blank.",
) : DroidMentorException(
    errorCode = "EMPTY_MESSAGE",
    description = description,
)

/** The message was created by a different chat (its chatId differs) or is not present in this one. */
class MessageDoesNotBelongToChatException(
    description: String = "The message does not belong to this chat.",
) : DroidMentorException(
    errorCode = "MESSAGE_NOT_IN_CHAT",
    description = description,
)

/** The requested index is outside the bounds of the message list. */
class MessageIndexOutOfBoundsException(
    val index: Int,
    description: String = "No message at index $index.",
) : DroidMentorException(
    errorCode = "MESSAGE_INDEX_OUT_OF_BOUNDS",
    description = description,
)

/** An edit was attempted on a message that is not from the user (only user messages are editable). */
class NotUserMessageException(
    val index: Int,
    description: String = "Message at index $index is not a user message.",
) : DroidMentorException(
    errorCode = "NOT_USER_MESSAGE",
    description = description,
)

/** The USER/ASSISTANT alternation invariant would be broken. */
class InvalidMessageOrderException(
    description: String = "Messages must start with the user and alternate between user and assistant.",
) : DroidMentorException(
    errorCode = "INVALID_MESSAGE_ORDER",
    description = description,
)

/**
 * Immutable conversation between the user and the assistant.
 *
 * Every operation ([addUser], [addAssistant], [edit]) returns a new [Chat]; the original is never modified.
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

    /**
     * Appends a user message to the end of this chat.
     * Fails if the content is blank or if the sender breaks the
     * USER/ASSISTANT alternation.
     */
    fun addUser(message: String): Result<Chat> {
        // Invariant: content is never blank.
        if (message.isBlank()) return failure(EmptyMessageException())

        // A user message is only allowed on an empty chat or right after an assistant message.
        if (messages.isNotEmpty() && messages.last() !is Message.MessageAssistant)
            return failure(InvalidMessageOrderException())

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
    fun addAssistant(message: String): Result<Chat> {
        if (message.isBlank()) return failure(EmptyMessageException())

        // An assistant message can only follow a user message (so never on an empty chat).
        if (messages.isEmpty() || messages.last() !is Message.MessageUser)
            return failure(InvalidMessageOrderException())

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
    ): Result<Chat> {
        // The message was created by another chat.
        if (message.chatId != id) {
            return failure(MessageDoesNotBelongToChatException())
        }

        val editedMessage = message.edit(newContent).getOrElse {
            return failure(it)
        }

        val newMessages = messages.takeWhile { it != message } + editedMessage
        if (newMessages.size == messages.size && newMessages.last() != editedMessage) {
            // The message was not found in the chat.
            return failure(MessageDoesNotBelongToChatException())
        }

        return success(copy(messages = newMessages))
    }

    /**
     * Edits the message at position [idx] (0-based), with the same effect as
     * the overload that takes the message itself.
     *
     * Fails if [idx] is out of bounds or the message is not from the user.
     */
    fun edit(idx: Int, newContent: String): Result<Chat> {
        val message = messages.getOrNull(idx)
            ?: return failure(MessageIndexOutOfBoundsException(idx))

        if (message !is Message.MessageUser) {
            return failure(
                NotUserMessageException(idx, "Only user messages can be edited.")
            )
        }

        return edit(message, newContent)
    }

    override fun iterator(): Iterator<Message> = messages.iterator()

    companion object {
        /**
         * Creates a chat with pre-selected messages, such as a persisted conversation.
         *
         * Messages are replayed in order through [addUser] and [addAssistant], so the
         * result fails with the same exception if the history is invalid (blank content
         * or broken USER/ASSISTANT alternation).
         *
         * @param history the messages as strings, starting with user, oldest first.
         */
        fun restore(
            id: Int,
            title: String,
            history: List<String>,
        ): Result<Chat> {
            var chat = Chat(id, title)
            // Position 0 is a user message, then it alternates.
            var isUser = true
            for (content in history) {
                // Re-validates every invariant by reusing the normal operations;
                // the first error aborts the whole restore.
                chat = if (isUser)
                    chat.addUser(content).getOrElse { return failure(it) }
                else
                    chat.addAssistant(content).getOrElse { return failure(it) }
                isUser = !isUser
            }
            return success(chat)
        }
    }
}