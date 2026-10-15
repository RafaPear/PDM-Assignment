package pt.isel.pdm.core.exception

/** The message content is empty or only whitespace. */
class EmptyMessageException(
    description: String = "Message content must not be blank.",
) : DroidMentorException(
    errorCode = "EMPTY_MESSAGE",
    description = description,
)