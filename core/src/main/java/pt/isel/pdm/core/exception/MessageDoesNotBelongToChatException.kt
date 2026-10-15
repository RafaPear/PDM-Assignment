package pt.isel.pdm.core.exception

/** The message was created by a different chat (its chatId differs) or is not present in this one. */
class MessageDoesNotBelongToChatException(
    description: String = "The message does not belong to this chat.",
) : DroidMentorException(
    errorCode = "MESSAGE_NOT_IN_CHAT",
    description = description,
)