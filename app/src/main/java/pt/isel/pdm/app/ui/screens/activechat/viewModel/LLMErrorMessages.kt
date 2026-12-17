package pt.isel.pdm.app.ui.screens.activechat.viewModel

import pt.isel.pdm.core.llm.LLMError

internal fun LLMError.toErrorMessage(): String = when (this) {
    LLMError.InvalidModel -> "Selected model is invalid."
    LLMError.InvalidProvider -> "Invalid LLM provider."
    LLMError.InvalidInput -> "Invalid input message."
    LLMError.ProviderUnavailable -> "LLM provider is currently unavailable."
    is LLMError.ProviderOverloaded -> "LLM provider overloaded: $message"
    is LLMError.ProviderRejected -> "LLM provider error (status $message)."
    LLMError.EmptyResponse -> "LLM provider returned empty response."
    LLMError.Unknown -> "Unknown LLM provider error."
}
