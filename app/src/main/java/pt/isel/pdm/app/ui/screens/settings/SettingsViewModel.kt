package pt.isel.pdm.app.ui.screens.settings

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pt.isel.pdm.app.ui.screens.BasicViewModel
import pt.isel.pdm.app.ui.screens.settings.SettingsScreenState.LoadError
import pt.isel.pdm.app.ui.screens.settings.SettingsScreenState.Loading
import pt.isel.pdm.app.ui.screens.settings.SettingsScreenState.Modified
import pt.isel.pdm.app.ui.screens.settings.SettingsScreenState.Original
import pt.isel.pdm.app.ui.screens.settings.SettingsScreenState.SaveError
import pt.isel.pdm.app.ui.screens.settings.SettingsScreenState.Saving
import pt.isel.pdm.core.repositorys.CredentialsRepository
import java.io.IOException
import kotlin.time.Duration.Companion.seconds

class SettingsViewModel(
    private val repository: CredentialsRepository
) : BasicViewModel() {

    private val _state = MutableStateFlow<SettingsScreenState>(Loading)
    val state: StateFlow<SettingsScreenState> = _state.asStateFlow()

    private var persistedApiKey: String = ""

    init {
        viewModelScope.launch {
            _state.value = try {
                persistedApiKey = repository.getApiKey().orEmpty()
                Original(apiKey = persistedApiKey)
            } catch (e: IOException) {
                LoadError(error = e)
            }
        }
    }

    fun onApiKeyChange(newKey: String) {
        val currentState = _state.value
        if (currentState !is Original && currentState !is Modified) return

        val modified = Modified(apiKey = newKey)
        val hasInitialValue = newKey == persistedApiKey

        _state.value =
            if (modified.isApiKeyValid && hasInitialValue) Original(apiKey = newKey)
            else modified
    }

    fun onSave() {
        val currentState = _state.value
        if (currentState !is Modified || !currentState.isSaveEnabled) return

        val keyToSave = currentState.apiKey.trim()
        _state.value = Saving(apiKey = currentState.apiKey)

        viewModelScope.launch {
            delay(1.seconds) // Simulate a saving delay
            _state.value = try {
                repository.setApiKey(keyToSave)
                persistedApiKey = keyToSave
                Original(apiKey = persistedApiKey, showSaveConfirmation = true)
            } catch (e: IOException) {
                SaveError(error = e, apiKey = currentState.apiKey)
            }
        }
    }

    fun onSaveErrorDismissed() {
        if (_state.value !is SaveError) return
        _state.value = Original(apiKey = persistedApiKey)
    }

    fun onSaveConfirmationShown() {
        val currentState = _state.value
        if (currentState !is Original || !currentState.showSaveConfirmation) return
        _state.value = Original(apiKey = currentState.apiKey)
    }

    companion object {
        fun factory(repository: CredentialsRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    SettingsViewModel(repository = repository)
                }
            }
    }
}
