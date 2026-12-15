package pt.isel.pdm.app.adapters.fakes

import pt.isel.pdm.core.repository.CredentialsRepository

class FakeCredentialsRepository(
    initialKey: String? = null,
    initialModel: String? = null,
    initialProvider: String? = null,
) : CredentialsRepository {

    private var storedKey: String? = initialKey
    private var storedModel: String? = initialModel
    private var storedProvider: String? = initialProvider

    override suspend fun getApiKey(): String? = storedKey

    override suspend fun setApiKey(apiKey: String) {
        val trimmedKey = apiKey.trim()
        require(trimmedKey.isNotEmpty()) { "API key cannot be blank" }
        storedKey = trimmedKey
    }

    override suspend fun clearApiKey() {
        storedKey = null
    }

    override suspend fun getSelectedModel(): String? = storedModel

    override suspend fun setSelectedModel(modelName: String) {
        storedModel = modelName
    }

    override suspend fun getSelectedProvider(): String? = storedProvider

    override suspend fun setSelectedProvider(providerName: String) {
        storedProvider = providerName
    }
}
