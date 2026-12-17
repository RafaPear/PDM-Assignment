package pt.isel.pdm.app.ui.screens.activechat.viewModel.models

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pt.isel.pdm.app.ui.screens.Severity
import pt.isel.pdm.app.ui.screens.activechat.viewModel.toErrorMessage
import pt.isel.pdm.core.llm.LLMClient
import pt.isel.pdm.core.llm.LLMModel
import pt.isel.pdm.core.llm.LLMProvider
import pt.isel.pdm.core.repository.CredentialsRepository
import pt.isel.pdm.core.repository.ModelRepository
import pt.isel.pdm.utils.Either

/**
 * Models are managed by [ModelRepository]: the UI only observes [availableModels] and [context].
 * Models are fetched from the client only when the repository is empty or when an explicit
 * refresh is requested (e.g. after an error). When new models are stored in the repository,
 * [availableModels] and [context] are updated automatically.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class ModelSelector(
    private val scope: CoroutineScope,
    private val credentialsRepository: CredentialsRepository?,
    private val modelRepository: ModelRepository,
    private val clientFactory: LLMClientFactory,
    private val onError: (message: String, severity: Severity) -> Unit,
) {
    private val currentProvider = MutableStateFlow<LLMProvider?>(null)
    private val selectedModelName = MutableStateFlow<String?>(null)
    private val client = MutableStateFlow<LLMClient?>(null)
    private var loadJob: Job? = null

    private val _isFetching = MutableStateFlow(false)
    val isFetching: StateFlow<Boolean> = _isFetching.asStateFlow()

    val availableModels: StateFlow<List<LLMModel>> = currentProvider
        .filterNotNull()
        .flatMapLatest { provider ->
            modelRepository.observeModels(provider).onStart { emit(emptyList()) }
        }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    val context: StateFlow<ActiveModelContext> =
        combine(
            currentProvider,
            availableModels,
            selectedModelName,
            client
        ) { provider, models, name, client ->
            val ofProvider = models.filter { it.provider == provider }
            ActiveModelContext(
                model = ofProvider.firstOrNull { it.name == name } ?: ofProvider.firstOrNull(),
                provider = provider,
                client = client,
            )
        }.stateIn(scope, SharingStarted.Eagerly, ActiveModelContext())


    fun loadInitial() {
        val previous = loadJob
        loadJob = scope.launch {
            previous?.cancelAndJoin()
            loadModels(resolveProvider(), force = false)
        }
    }

    fun refreshModels() {
        load(currentProvider.value ?: LLMProvider.default, force = true)
    }

    fun ensureModelsLoaded() {
        if (
            loadJob?.isActive == true ||
            (availableModels.value.isNotEmpty() && client.value != null)
        ) return
        load(currentProvider.value ?: LLMProvider.default, force = false)
    }

    fun selectProvider(provider: LLMProvider) {
        if (provider == LLMProvider.EMPTY || provider == currentProvider.value) return

        scope.launch {
            catching(
                onError = { e ->
                    onError(
                        "Error occurred while saving selected provider: ${e.message}",
                        Severity.WARNING
                    )
                }
            ) { credentialsRepository?.setSelectedProvider(provider.name) }
            load(provider, force = false)
        }
    }

    fun selectModel(model: LLMModel) {
        if (model == context.value.model || model.provider != currentProvider.value) return

        selectedModelName.value = model.name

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

    /**
     * Fetches models only if none are available or if forced.
     */
    private fun load(provider: LLMProvider, force: Boolean) {
        val previous = loadJob
        loadJob = scope.launch {
            previous?.cancelAndJoin()
            loadModels(provider, force)
        }
    }

    private suspend fun loadModels(provider: LLMProvider, force: Boolean) {
        if (provider !in LLMProvider.available) {
            onError("${provider.simpleName} is not implemented yet.", Severity.WARNING)
            return
        }

        client.value = null
        currentProvider.value = provider
        selectedModelName.value =
            catching(onError = { null }) { credentialsRepository?.getSelectedModel() }

        val apiKey = getApiKey()
        if (apiKey.isNullOrBlank()) {
            onError("No API key available.", Severity.WARNING)
            return
        }

        val newClient = clientFactory(provider, apiKey)
        client.value = newClient

        if (force || modelRepository.observeModels(provider).first().isEmpty()) {
            fetchModels(provider, newClient, force)
        }
    }

    private suspend fun fetchModels(provider: LLMProvider, client: LLMClient, force: Boolean) {
        _isFetching.value = true
        try {
            when (val result = client.getModels(force)) {
                is Either.Success ->
                    if (result.value.isEmpty()) {
                        fail(
                            provider,
                            "No models available for ${provider.simpleName} and key, " +
                                    "please check if the key is correct",
                            Severity.WARNING,
                        )
                    } else {
                        modelRepository.setModels(provider, result.value)
                    }

                is Either.Failure -> fail(
                    provider,
                    "Error occurred while fetching models: ${result.value.toErrorMessage()}",
                    Severity.WARNING,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            fail(provider, "Unexpected error occurred: ${e.message}", Severity.WARNING)
        } finally {
            _isFetching.value = false
        }
    }

    private suspend fun fail(provider: LLMProvider, message: String, severity: Severity) {
        modelRepository.clearModels(provider)
        onError(message, severity)
    }

    private suspend fun getApiKey(): String? = catching(
        onError = { e ->
            onError("Failed to get API key: ${e.message}", Severity.CRITICAL)
            null
        }
    ) { credentialsRepository?.getApiKey() }
}
