package pt.isel.pdm.core.repository

interface CredentialsRepository {
    suspend fun getApiKey(): String?
    suspend fun setApiKey(apiKey: String)
    suspend fun clearApiKey()
    suspend fun getSelectedModel(): String?
    suspend fun setSelectedModel(modelName: String)
    suspend fun getSelectedProvider(): String?
    suspend fun setSelectedProvider(providerName: String)
}
