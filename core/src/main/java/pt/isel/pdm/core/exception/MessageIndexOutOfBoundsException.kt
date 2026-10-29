package pt.isel.pdm.core.exception

/** The requested index is outside the bounds of the message list. */
class MessageIndexOutOfBoundsException(
    val index: Int,
    description: String = "No message at index $index.",
) : DroidMentorException(
    errorCode = "MESSAGE_INDEX_OUT_OF_BOUNDS",
    description = description,
)