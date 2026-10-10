package pt.isel.core

class EmptyMessageException(
    description: String = "The message cannot be empty.",
) : DroidMentorException(
    errorCode = "EMPTY_MESSAGE",
    description = description,
)

enum class Sender {
    USER,
    AGENT
}


class Chat(
    val id: UInt,
    val title: String,
) : Iterable<Message> {
    private var head: Message? = null
    private var tail: Message? = null

    fun add(message: Message) {
        message.previous = tail
        message.next = null

        tail?.next = message

        if (head == null) {
            head = message
        }

        tail = message
    }

    fun discardFollowingMessages(message: Message) {
        val following = message.next ?: return

        message.next = null
        following.previous = null
        tail = message
    }

    override fun iterator(): Iterator<Message> =
        sequence {
            var current = head

            while (current != null) {
                yield(current)
                current = current.next
            }
        }.iterator()
}

sealed class Message(
    open val id: UInt,
    open val content: String,
    val sender: Sender,
) {
    var previous: Message? = null
        internal set
    var next: Message? = null
        internal set

}


data class MessageUser(
    override val id: UInt,
    override val content: String,
) : Message(id, content, Sender.USER) {
    fun edit(newMessage: String): Result<MessageUser> =
        if (newMessage.isBlank())
            Result.failure(EmptyMessageException())
        else
            Result.success(this.copy(content = newMessage))

}

data class MessageAgent(
    override val id: UInt,
    override val content: String,
) : Message(id, content, Sender.AGENT)
