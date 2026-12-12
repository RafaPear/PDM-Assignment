package pt.isel.pdm.app.adapters.fakes

import pt.isel.pdm.core.repository.CredentialsRepository

class FakeCredentialsRepository(
    initialKey: String? = null
) : CredentialsRepository {

    private var storedKey: String? = initialKey

    override suspend fun getApiKey(): String? = storedKey

    override suspend fun setApiKey(apiKey: String) {
        val trimmedKey = apiKey.trim()
        require(trimmedKey.isNotEmpty()) { "API key cannot be blank" }
        storedKey = trimmedKey
    }

    override suspend fun clearApiKey() {
        storedKey = null
    }
}