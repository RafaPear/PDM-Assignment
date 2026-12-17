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
        val key = store.data.first()[apiKeyPreference] ?: return null
        val sanitized = key.replace(Regex("[\\r\\n]"), "").trim()
        return sanitized.ifEmpty { null }
    }

    override suspend fun setApiKey(apiKey: String) {
        val sanitized = apiKey.replace(Regex("[\\r\\n]"), "").trim()
        require(sanitized.isNotEmpty()) { "API key cannot be blank" }
        store.edit { preferences ->
            preferences[apiKeyPreference] = sanitized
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
