package pt.isel.core

import kotlin.Result.Companion.failure
import kotlin.Result.Companion.success

/**
 * Exception thrown when a message has empty or blank content.
 */
class EmptyMessageException(
    description: String = "Message content must not be blank.",
) : DroidMentorException(
    errorCode = "EMPTY_MESSAGE",
    description = description,
)

/**
 * Exception thrown when a message does not belong to the expected chat.
 */
class MessageDoesNotBelongToChatException(
    description: String = "The message does not belong to this chat.",
) : DroidMentorException(
    errorCode = "MESSAGE_NOT_IN_CHAT",
    description = description,
)

/**
 * Identifies who sent a message.
 */
enum class Sender {
    USER,
    ASSISTANT,
}

/**
 * Represents a conversation as a doubly linked list of messages.
 *
 * The chat maintains references to its first and last messages,
 * allowing messages to be appended and removed from the end efficiently.
 */
class Chat(
    val id: UInt,
    val title: String,
) : Iterable<Message> {

    private var head: Message? = null
    private var tail: Message? = null

    /**
     * Appends a message to the end of this chat.
     *
     * @param message The message to append.
     * @return A successful result containing the message, or a failure
     * if the message already belongs to a chat.
     */
    fun add(message: Message): Result<Message> {
        if (message.chat != null) {
            return failure(
                MessageDoesNotBelongToChatException(
                    "The message already belongs to a chat.",
                )
            )
        }

        message.chat = this
        message.previous = tail
        message.next = null

        tail?.next = message

        if (head == null) {
            head = message
        }

        tail = message

        return success(message)
    }

    /**
     * Edits a user message and discards every message that follows it.
     *
     * A successful edit replaces the original message while preserving
     * its position, then removes all subsequent messages from the chat.
     *
     * @param message The user message to edit.
     * @param newContent The replacement content.
     * @return A successful result containing the edited message,
     * or a failure if the message does not belong to this chat
     * or its new content is blank.
     */
    fun edit(
        message: MessageUser,
        newContent: String,
    ): Result<MessageUser> {
        if (message.chat !== this) {
            return failure(MessageDoesNotBelongToChatException())
        }

        val editedMessage = message.edit(newContent).getOrElse {
            return failure(it)
        }

        replaceMessage(message, editedMessage)
        discardFollowingMessages(editedMessage)

        return success(editedMessage)
    }

    /**
     * Replaces a message without changing its position in the linked list.
     *
     * The replacement inherits the original message's previous and next
     * links. The original message is then detached from the chat.
     *
     * @param old The message to replace.
     * @param replacement The new message.
     */
    private fun replaceMessage(
        old: Message,
        replacement: Message,
    ) {
        val previous = old.previous
        val next = old.next

        replacement.chat = this
        replacement.previous = previous
        replacement.next = next

        if (previous != null) {
            previous.next = replacement
        } else {
            head = replacement
        }

        if (next != null) {
            next.previous = replacement
        } else {
            tail = replacement
        }

        // Detach the original message.
        old.chat = null
        old.previous = null
        old.next = null
    }

    /**
     * Discards all messages that follow the specified message.
     *
     * The specified message becomes the new tail. All discarded messages
     * are detached from the chat and from one another.
     *
     * @param message The message after which subsequent messages are removed.
     * @return A successful result containing the specified message,
     * or a failure if it does not belong to this chat.
     */
    fun discardFollowingMessages(
        message: Message,
    ): Result<Message> {
        if (message.chat !== this) {
            return failure(MessageDoesNotBelongToChatException())
        }

        val firstDiscarded = message.next
            ?: return success(message)

        // Cut the list immediately after the specified message.
        message.next = null
        tail = message

        // Detach every discarded node so it no longer belongs to this chat.
        var current: Message? = firstDiscarded

        while (current != null) {
            val next = current.next

            current.chat = null
            current.previous = null
            current.next = null

            current = next
        }

        return success(message)
    }

    /**
     * Returns an iterator that traverses the chat from oldest to newest.
     */
    override fun iterator(): Iterator<Message> =
        sequence {
            var current = head

            while (current != null) {
                yield(current)
                current = current.next
            }
        }.iterator()
}

/**
 * Base class for messages stored in a chat.
 *
 * Each message acts as a node in a doubly linked list.
 */
sealed class Message(
    open val id: UInt,
    open val content: String,
    val sender: Sender,
) {
    /**
     * The chat to which this message currently belongs, if any.
     */
    internal var chat: Chat? = null

    /**
     * The previous message in the chat.
     */
    var previous: Message? = null
        internal set

    /**
     * The next message in the chat.
     */
    var next: Message? = null
        internal set
}

/**
 * Represents a message written by the user.
 */
data class MessageUser(
    override val id: UInt,
    override val content: String,
) : Message(id, content, Sender.USER) {

    /**
     * Creates an edited copy of this message.
     *
     * The original message remains unchanged.
     *
     * @param newContent The replacement content.
     * @return A successful result containing the edited copy,
     * or a failure if the new content is blank.
     */
    internal fun edit(
        newContent: String,
    ): Result<MessageUser> =
        if (newContent.isBlank()) {
            failure(EmptyMessageException())
        } else {
            success(copy(content = newContent))
        }
}

/**
 * Represents a response generated by the assistant.
 */
data class MessageAssistant(
    override val id: UInt,
    override val content: String,
) : Message(id, content, Sender.ASSISTANT)