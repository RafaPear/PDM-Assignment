package pt.isel.pdm.app.ui.screens.activechat.viewModel.models

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.screens.activechat.viewModel.toErrorMessage
import pt.isel.pdm.core.llm.LLMClient
import pt.isel.pdm.core.llm.LLMModel
import pt.isel.pdm.core.llm.LLMProvider
import pt.isel.pdm.core.repository.CredentialsRepository
import pt.isel.pdm.utils.Either

internal class ModelSelector(
    private val scope: CoroutineScope,
    private val credentialsRepository: CredentialsRepository?,
    private val clientFactory: LLMClientFactory,
    private val onError: (message: String, severity: Severity) -> Unit,
) {
    private var loadJob: Job? = null

    private val _isFetching = MutableStateFlow(false)
    val isFetching: StateFlow<Boolean> = _isFetching.asStateFlow()

    private val _availableModels = MutableStateFlow<List<LLMModel>>(emptyList())
    val availableModels: StateFlow<List<LLMModel>> = _availableModels.asStateFlow()

    private val _context = MutableStateFlow(ActiveModelContext())
    val context: StateFlow<ActiveModelContext> = _context.asStateFlow()


    fun loadInitial() {
        scope.launch { load(resolveProvider()) }
    }

    fun selectProvider(provider: LLMProvider) {
        if (provider == LLMProvider.EMPTY || provider == _context.value.provider) return

        scope.launch {
            catching(
                onError = { e ->
                    onError(
                        "Error occurred while saving selected provider: ${e.message}",
                        Severity.WARNING
                    )
                }
            ) { credentialsRepository?.setSelectedProvider(provider.name) }
            load(provider)
        }
    }

    fun selectModel(model: LLMModel) {
        val current = _context.value
        if (model == current.model || model.provider != current.provider) return

        _context.value = current.copy(model = model)

        scope.launch {
            catching(
                onError = { e ->
                    onError(
                        "Error occurred while saving selected model: ${e.message}",
                        Severity.WARNING
                    )
                }
            ) { credentialsRepository?.setSelectedModel(model.name) }
        }
    }


    private suspend fun resolveProvider(): LLMProvider = catching(
        onError = { e ->
            onError(
                "Error occurred while fetching selected provider: ${e.message} \n" +
                        "The default (${LLMProvider.default.simpleName}) provider will be used.",
                Severity.WARNING,
            )
            LLMProvider.default
        }
    ) {
        val savedName = credentialsRepository?.getSelectedProvider()
        val saved = LLMProvider.available.firstOrNull { it.name == savedName }
        if (saved != null) {
            saved
        } else {
            credentialsRepository?.setSelectedProvider(LLMProvider.default.name)
            LLMProvider.default
        }
    }

    private fun load(provider: LLMProvider) {
        val previous = loadJob
        loadJob = scope.launch {
            previous?.cancelAndJoin()
            fetchModels(provider)
        }
    }

    private suspend fun fetchModels(provider: LLMProvider) {
        if (provider !in LLMProvider.available) {
            onError("${provider.simpleName} is not implemented yet.", Severity.WARNING)
            return
        }

        _availableModels.value = emptyList()
        _context.value = ActiveModelContext(provider = provider)

        _isFetching.value = true
        try {
            val apiKey = getApiKey()
            if (apiKey.isNullOrBlank()) {
                onError("No API key available.", Severity.WARNING)
                return
            }

            val savedModelName = catching(
                onError = { e ->
                    onError(
                        "Error occurred while fetching selected model: ${e.message}",
                        Severity.WARNING
                    )
                    return
                }
            ) { credentialsRepository?.getSelectedModel() }

            val client = clientFactory(provider, apiKey)
            when (val result = client.getModels()) {
                is Either.Success -> applyModels(client, result.value, savedModelName, provider)
                is Either.Failure -> onError(
                    "Error occurred while fetching models: ${result.value.toErrorMessage()}",
                    Severity.WARNING,
                )
            }
        } catch (e: Exception) {
            onError("Unexpected error occurred: ${e.message}", Severity.CRITICAL)
        } finally {
            _isFetching.value = false
        }
    }

    private fun applyModels(
        client: LLMClient,
        models: List<LLMModel>,
        savedModelName: String?,
        provider: LLMProvider,
    ) {
        if (models.isEmpty()) {
            onError(
                "No models available for ${provider.simpleName} and key, " +
                        "please check if the key is correct",
                Severity.WARNING,
            )
            return
        }
        _availableModels.value = models
        _context.value = ActiveModelContext(
            model = models.firstOrNull { it.name == savedModelName } ?: models.first(),
            client = client,
        )
    }

    private suspend fun getApiKey(): String? = catching(
        onError = { e ->
            onError("Failed to get API key: ${e.message}", Severity.CRITICAL)
            null
        }
    ) { credentialsRepository?.getApiKey() }
}
