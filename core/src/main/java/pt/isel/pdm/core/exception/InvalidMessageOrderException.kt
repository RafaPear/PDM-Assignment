package pt.isel.pdm.core.exception

/** The USER/ASSISTANT alternation invariant would be broken. */
class InvalidMessageOrderException(
    description: String = "Messages must start with the user and alternate between user and assistant.",
) : DroidMentorException(
    errorCode = "INVALID_MESSAGE_ORDER",
    description = description,
)