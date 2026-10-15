package pt.isel.pdm.core.exception

/** An edit was attempted on a message that is not from the user (only user messages are editable). */
class NotUserMessageException(
    val index: Int,
    description: String = "Message at index $index is not a user message.",
) : DroidMentorException(
    errorCode = "NOT_USER_MESSAGE",
    description = description,
)