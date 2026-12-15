package pt.isel.pdm.app.ui.screens.activechat.viewModel.models

import pt.isel.pdm.core.llm.LLMClient
import pt.isel.pdm.core.llm.LLMProvider
import pt.isel.pdm.llm.GeminiLLMClient

typealias LLMClientFactory = (LLMProvider, String) -> LLMClient

internal fun createProviderClient(provider: LLMProvider, apiKey: String): LLMClient =
    when (provider) {
        LLMProvider.GEMINI -> GeminiLLMClient(apiKey)
        else -> error("No client is implemented for $provider")
    }
