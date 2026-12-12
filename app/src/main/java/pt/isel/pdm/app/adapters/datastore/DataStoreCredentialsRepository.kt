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
}