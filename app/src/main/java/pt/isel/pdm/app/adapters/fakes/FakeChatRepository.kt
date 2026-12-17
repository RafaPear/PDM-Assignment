package pt.isel.pdm.app.adapters.fakes

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message
import pt.isel.pdm.core.repository.ChatRepository
import pt.isel.pdm.utils.Either

class FakeChatRepository(
    initialChats: List<Chat> = emptyList()
) : ChatRepository {

    private val chatsList = initialChats.toMutableList()
    private var nextId = (chatsList.maxOfOrNull { it.id } ?: 0) + 1

    private val _chatsFlow = MutableStateFlow(chatsList.toList())
    override val chats: StateFlow<List<Chat>> = _chatsFlow.asStateFlow()

    private fun notifyChanges() {
        _chatsFlow.value = chatsList.toList()
    }

    override suspend fun createChat(title: String): Result<Chat> {
        val newChat = Chat(nextId++, title)
        chatsList.add(newChat)
        notifyChanges()
        return Result.success(newChat)
    }

    override suspend fun removeChat(id: Int): Result<Unit> {
        val removed = chatsList.removeIf { it.id == id }
        if (removed) {
            notifyChanges()
            return Result.success(Unit)
        } else {
            return Result.failure(IllegalArgumentException("Chat $id not found"))
        }
    }

    override suspend fun saveChat(chat: Chat): Result<Unit> {
        val index = chatsList.indexOfFirst { it.id == chat.id }
        if (index != -1) {
            chatsList[index] = chat
        } else {
            chatsList.add(chat)
        }
        notifyChanges()
        return Result.success(Unit)
    }

    override suspend fun saveMessage(
        chatId: Int,
        position: Int,
        message: Message
    ): Result<Unit> {
        val chatIndex = chatsList.indexOfFirst { it.id == chatId }
        val result = when {
            chatIndex == -1 -> Result.failure(NoSuchElementException("Chat $chatId not found"))
            else -> {
                val chat = chatsList[chatIndex]
                if (message.chatId != chatId || position != chat.size) {
                    Result.failure(IllegalArgumentException("Invalid message position or chat"))
                } else {
                    val history = chat.map { it.content } + message.content
                    when (val updatedChat = Chat.restore(chat.id, chat.title, history)) {
                        is Either.Success -> {
                            chatsList[chatIndex] = updatedChat.value
                            notifyChanges()
                            Result.success(Unit)
                        }

                        is Either.Failure ->
                            Result.failure(IllegalArgumentException(updatedChat.value.toString()))
                    }
                }
            }
        }
        return result
    }

    override suspend fun removeMessagesCascade(chatId: Int, position: Int): Result<Unit> {
        val chatIndex = chatsList.indexOfFirst { it.id == chatId }
        if (chatIndex == -1) {
            return Result.failure(NoSuchElementException("Chat $chatId not found"))
        }

        val chat = chatsList[chatIndex]
        val updatedChat = chat.removeCascade(position)
        return when (updatedChat) {
            is Either.Success -> {
                chatsList[chatIndex] = updatedChat.value
                notifyChanges()
                Result.success(Unit)
            }

            is Either.Failure -> Result.failure(IllegalArgumentException(updatedChat.value.toString()))
        }
    }

    override suspend fun getChatById(id: Int): Result<Chat> {
        val chat = chatsList.find { it.id == id }
        return if (chat != null) {
            Result.success(chat)
        } else {
            Result.failure(NoSuchElementException("Chat $id not found"))
        }
    }

    override suspend fun getChatsPaged(page: Int, pageSize: Int): Result<List<Chat>> {
        val fromIndex = page * pageSize
        if (fromIndex >= chatsList.size) return Result.success(emptyList())
        val toIndex = minOf(fromIndex + pageSize, chatsList.size)
        return Result.success(chatsList.subList(fromIndex, toIndex))
    }
}
