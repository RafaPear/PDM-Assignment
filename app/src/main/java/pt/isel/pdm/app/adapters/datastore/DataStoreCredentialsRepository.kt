package pt.isel.pdm.app.adapters.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import pt.isel.pdm.core.repository.CredentialsRepository

class DataStoreCredentialsRepository(
    private val store: DataStore<Preferences>
) : CredentialsRepository {

    private val apiKeyPreference = stringPreferencesKey("gemini-api-key")
    private val selectedModelPreference = stringPreferencesKey("selected-llm-model")
    private val selectedProviderPreference = stringPreferencesKey("selected-llm-provider")

    override suspend fun getApiKey(): String? {
        return store.data.first()[apiKeyPreference]
    }

    override suspend fun setApiKey(apiKey: String) {
        val trimmedKey = apiKey.trim()
        require(trimmedKey.isNotEmpty()) { "API key cannot be blank" }
        store.edit { preferences ->
            preferences[apiKeyPreference] = trimmedKey
        }
    }

    override suspend fun clearApiKey() {
        store.edit { preferences ->
            preferences.remove(apiKeyPreference)
        }
    }

    override suspend fun getSelectedModel(): String? {
        return store.data.first()[selectedModelPreference]
    }

    override suspend fun setSelectedModel(modelName: String) {
        store.edit { preferences ->
            preferences[selectedModelPreference] = modelName
        }
    }

    override suspend fun getSelectedProvider(): String? {
        return store.data.first()[selectedProviderPreference]
    }

    override suspend fun setSelectedProvider(providerName: String) {
        store.edit { preferences ->
            preferences[selectedProviderPreference] = providerName
        }
    }
}
