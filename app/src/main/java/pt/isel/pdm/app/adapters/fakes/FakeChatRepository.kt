package pt.isel.pdm.app.adapters.fakes

import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.repositorys.ChatRepository

class FakeChatRepository(
    initialChats: List<Chat> = emptyList()
) : ChatRepository {

    private val chats = initialChats.toMutableList()
    private var nextId = (chats.maxOfOrNull { it.id } ?: 0) + 1

    override suspend fun createChat(title: String): Result<Chat> {
        val newChat = Chat(nextId++, title)
        chats.add(newChat)
        return Result.success(newChat)
    }

    override suspend fun removeChat(id: Int): Result<Unit> {
        val removed = chats.removeIf { it.id == id }
        return if (removed) {
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Chat $id not found"))
        }
    }

    override suspend fun saveChat(chat: Chat): Result<Unit> {
        val index = chats.indexOfFirst { it.id == chat.id }
        if (index != -1) {
            chats[index] = chat
        } else {
            chats.add(chat)
        }
        return Result.success(Unit)
    }

    override suspend fun getChatById(id: Int): Result<Chat> {
        val chat = chats.find { it.id == id }
        return if (chat != null) {
            Result.success(chat)
        } else {
            Result.failure(NoSuchElementException("Chat $id not found"))
        }
    }

    override suspend fun getChatsPaged(page: Int, pageSize: Int): Result<List<Chat>> {
        val fromIndex = page * pageSize
        if (fromIndex >= chats.size) return Result.success(emptyList())
        val toIndex = minOf(fromIndex + pageSize, chats.size)
        return Result.success(chats.subList(fromIndex, toIndex))
    }
}
