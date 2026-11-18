package pt.isel.pdm.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pt.isel.pdm.core.repositorys.CredentialsRepository

sealed interface SettingsScreenState {
    data object Loading : SettingsScreenState
    data class Editing(
        val apiKey: String,
        val isSaving: Boolean = false
    ) : SettingsScreenState

    data object Saved : SettingsScreenState
}

class SettingsViewModel(
    private val repository: CredentialsRepository
) : ViewModel() {

    private val _state = MutableStateFlow<SettingsScreenState>(SettingsScreenState.Loading)
    val state: StateFlow<SettingsScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val storedKey = repository.getApiKey().orEmpty()
            _state.value = SettingsScreenState.Editing(apiKey = storedKey)
        }
    }

    fun updateApiKeyInput(newKey: String) {
        val currentState = _state.value
        if (currentState is SettingsScreenState.Editing && !currentState.isSaving) {
            _state.value = currentState.copy(apiKey = newKey)
        }
    }

    fun saveApiKey() {
        val currentState = _state.value
        if (currentState is SettingsScreenState.Editing && currentState.apiKey.isNotBlank()) {
            _state.value = currentState.copy(isSaving = true)
            viewModelScope.launch {
                if (currentState.apiKey.isBlank()) {
                    repository.clearApiKey()
                } else {
                    repository.setApiKey(currentState.apiKey)
                }
                _state.value = SettingsScreenState.Saved
            }
        }
    }

    companion object {
        fun factory(repository: CredentialsRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    SettingsViewModel(repository)
                }
            }
    }
}