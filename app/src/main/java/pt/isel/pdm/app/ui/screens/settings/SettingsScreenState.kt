package pt.isel.pdm.app.ui.screens.settings

import pt.isel.pdm.app.ui.screens.AppError
import pt.isel.pdm.app.ui.screens.Severity

sealed class SettingsScreenState {

    data object Loading : SettingsScreenState()

    data class LoadError(
        val error: Throwable,
        override val message: String = error.message ?: "Failed to load settings",
        override val severity: Severity = Severity.CRITICAL,
    ) : SettingsScreenState(), AppError

    sealed class WithValue : SettingsScreenState() {
        abstract val apiKey: String

        val isApiKeyValid: Boolean
            get() = apiKey.isNotBlank()
    }

    data class Original(
        override val apiKey: String = "",
        val showSaveConfirmation: Boolean = false,
    ) : WithValue()

    data class Modified(override val apiKey: String) : WithValue()

    data class Saving(override val apiKey: String) : WithValue()

    data class SaveError(
        val error: Throwable,
        override val apiKey: String,
        override val message: String = error.message ?: "Failed to save settings",
        override val severity: Severity = Severity.CRITICAL,
    ) : WithValue(), AppError

    val isInputEnabled: Boolean
        get() = this is Original || this is Modified

    val isValidationFeedbackVisible: Boolean
        get() = this is Modified

    val isSaveEnabled: Boolean
        get() = this is Modified && isApiKeyValid

    val isBackEnabled: Boolean
        get() = this !is Loading && this !is Saving
}
