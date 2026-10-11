package pt.isel.core

import pt.isel.core.Chat.Companion.restore
import kotlin.Result.Companion.failure
import kotlin.Result.Companion.success

// ---------- Exceptions ----------

class EmptyMessageException(
    description: String = "Message content must not be blank.",
) : DroidMentorException(
    errorCode = "EMPTY_MESSAGE",
    description = description,
)

class MessageDoesNotBelongToChatException(
    description: String = "The message does not belong to this chat.",
) : DroidMentorException(
    errorCode = "MESSAGE_NOT_IN_CHAT",
    description = description,
)

class MessageIndexOutOfBoundsException(
    val index: Int,
    description: String = "No message at index $index.",
) : DroidMentorException(
    errorCode = "MESSAGE_INDEX_OUT_OF_BOUNDS",
    description = description,
)

class NotUserMessageException(
    val index: Int,
    description: String = "Message at index $index is not a user message.",
) : DroidMentorException(
    errorCode = "NOT_USER_MESSAGE",
    description = description,
)

class InvalidMessageOrderException(
    description: String = "Messages must start with the user and alternate between user and assistant.",
) : DroidMentorException(
    errorCode = "INVALID_MESSAGE_ORDER",
    description = description,
)


/**
 * The sender of a message.
 *
 */
enum class Sender { USER, ASSISTANT }

/**
 * Immutable conversation between the user and the assistant.
 *
 * Every operation ([add], [edit]) returns a new [Chat]; the original is never modified.
 * Messages can only be created through a chat, which guarantees that every
 * message belongs to it ([Message.chatId] == [id]).
 *
 * Invariants:
 * - messages start with [Sender.USER] and strictly alternate USER/ASSISTANT;
 * - message content is never blank.
 *
 * To create an empty chat, use the public constructor.
 * To create a chat with pre-selected messages (for example, when loading a
 * conversation from the database), use [restore], which rebuilds the history
 * message by message and re-validates the invariants.
 *
 *  @constructor Internal: builds a chat from an existing message list. Used by [copy] to
 *  produce the new immutable instance. Outside this module, use the public constructor
 *  (empty chat) or [Chat.restore] (chat with pre-selected messages).
 *
 */
class Chat internal constructor(
    val id: Int,
    val title: String,
    private val messages: List<Message>, // Need to be here for copy
) : Iterable<Message> {

    /** Creates an empty chat. */
    constructor(id: Int, title: String) : this(id, title, emptyList())

    companion object {
        /**
         * Creates a chat with pre-selected messages, such as a persisted conversation.
         *
         * Messages are replayed in order through [add], so the result fails with the
         * same exception as [add] if the history is invalid (blank content or broken
         * USER/ASSISTANT alternation).
         *
         * @param history the messages as (sender, content) pairs, oldest first.
         */
        fun restore(
            id: Int,
            title: String,
            history: List<Pair<Sender, String>>,
        ): Result<Chat> {
            var chat = Chat(id, title)
            for ((sender, content) in history) {
                chat = chat.add(content, sender).getOrElse { return failure(it) }
            }
            return success(chat)
        }
    }

    private fun copy(
        id: Int? = null,
        title: String? = null,
        withMessages: List<Message>? = null,
    ): Chat = Chat(
        id = id ?: this.id,
        title = title ?: this.title,
        messages = withMessages ?: this.messages,
    )

    private fun newMessage(message: String, sender: Sender): Message =
        when (sender) {
            Sender.USER -> MessageUser(content = message, chatId = id)
            Sender.ASSISTANT -> MessageAssistant(content = message, chatId = id)
        }

    /**
     * Appends a message to the end of this chat.
     * Fails if the content is blank or if the sender breaks the
     * USER/ASSISTANT alternation.
     */
    fun add(message: String, sender: Sender): Result<Chat> {
        if (message.isBlank()) return failure(EmptyMessageException())

        val expected =
            if (messages.lastOrNull()?.sender == Sender.USER) Sender.ASSISTANT else Sender.USER
        if (sender != expected) return failure(InvalidMessageOrderException())

        return success(copy(withMessages = messages + newMessage(message, sender)))
    }

    /**
     * Edits a user message and discards every message that follows it.
     *
     * Fails if the message does not belong to this chat or its new content is blank.
     */
    fun edit(
        message: MessageUser,
        newContent: String,
    ): Result<Chat> {
        if (message.chatId != id) {
            return failure(MessageDoesNotBelongToChatException())
        }

        val editedMessage = message.edit(newContent).getOrElse {
            return failure(it)
        }

        return success(
            copy(withMessages = messages.takeWhile { it !== message } + editedMessage)
        )
    }

    fun edit(idx: Int, newContent: String): Result<Chat> {
        val message = messages.getOrNull(idx)
            ?: return failure(MessageIndexOutOfBoundsException(idx))

        if (message !is MessageUser) {
            return failure(
                NotUserMessageException(idx, "Only user messages can be edited.")
            )
        }

        return edit(message, newContent)
    }

    override fun iterator(): Iterator<Message> = messages.iterator()
}

/**
 * Base class for the messages of a [Chat].
 *
 * Messages cannot be created directly: the class is sealed (no subclasses outside
 * this module) and its subclasses have internal constructors. The only way to get
 * a message is through a [Chat], via [Chat.add] or [Chat.edit], which guarantees
 * that every message belongs to the chat that created it and was validated first.
 *
 * Messages are immutable.
 *
 * @property content the text of the message, never blank.
 * @property sender who wrote the message.
 * @property chatId the id of the [Chat] this message belongs to.
 */
sealed class Message(
    val content: String,
    val sender: Sender,
    val chatId: Int,
)

/**
 * A message written by the user.
 *
 * Internal constructor: instances are created only by [Chat].
 */
class MessageUser internal constructor(
    content: String,
    chatId: Int,
) : Message(content, Sender.USER, chatId) {

    /**
     * Creates an edited copy of this message, belonging to the same chat.
     * The original remains unchanged.
     *
     * Internal: it is only meant to be called by [Chat.edit], which is responsible for
     * placing the edited message in the chat and discarding the messages after it.
     *
     * @return the edited copy, or a failure with [EmptyMessageException] if [newContent] is blank.
     */
    internal fun edit(newContent: String): Result<MessageUser> =
        if (newContent.isBlank()) {
            failure(EmptyMessageException())
        } else {
            success(MessageUser(content = newContent, chatId = chatId))
        }
}

/**
 * A response generated by the assistant.
 *
 * Internal constructor: instances are created only by [Chat].
 */
class MessageAssistant internal constructor(
    content: String,
    chatId: Int,
) : Message(content, Sender.ASSISTANT, chatId)