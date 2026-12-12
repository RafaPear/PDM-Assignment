package pt.isel.pdm.core.repository

interface CredentialsRepository {
    suspend fun getApiKey(): String?
    suspend fun setApiKey(apiKey: String)
    suspend fun clearApiKey()
}