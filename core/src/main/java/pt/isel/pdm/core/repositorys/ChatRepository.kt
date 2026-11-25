package pt.isel.pdm.core.repositorys

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pt.isel.pdm.core.Chat

//TODO need to be reimplemented
interface ChatRepository {
    val chats: Flow<List<Chat>>
    suspend fun createChat(title: String): Result<Chat>
    suspend fun removeChat(id: Int): Result<Unit>
    suspend fun saveChat(chat: Chat): Result<Unit>
    suspend fun getChatById(id: Int): Result<Chat>
    suspend fun getChatsPaged(page: Int, pageSize: Int): Result<List<Chat>>

    fun getChatsPagedFlow(page: Int, pageSize: Int): Flow<List<Chat>> =
        chats.map { allChats ->
            val fromIndex = page * pageSize
            val lastIndex = fromIndex + pageSize
            if (fromIndex >= allChats.size) {
                emptyList()
            } else {
                val toIndex = if (lastIndex > allChats.size) allChats.size else lastIndex
                allChats.subList(fromIndex, toIndex)
            }
        }
}
