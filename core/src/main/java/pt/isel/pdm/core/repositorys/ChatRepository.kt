package pt.isel.pdm.core.repositorys

import pt.isel.pdm.core.Chat

interface ChatRepository {
    suspend fun createChat(title: String): Result<Chat>
    suspend fun removeChat(id: Int): Result<Unit>
    suspend fun saveChat(chat: Chat): Result<Unit>
    suspend fun getChatById(id: Int): Result<Chat?>
    suspend fun getChatsPaged(page: Int, pageSize: Int): Result<List<Chat>>
}
