package pt.isel.pdm.core.llm

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message
import pt.isel.pdm.core.llm.LLMClient.Companion.MAX_PARALLEL_PROBES
import pt.isel.pdm.utils.Either
import pt.isel.pdm.utils.failure
import pt.isel.pdm.utils.onFailure
import pt.isel.pdm.utils.success
import java.io.IOException


fun JsonElement.findMessage(): String? {
    return when (this) {
        is JsonObject -> {
            this["message"]?.jsonPrimitive?.contentOrNull
                ?: values.firstNotNullOfOrNull { it.findMessage() }
        }

        is JsonArray ->
            firstNotNullOfOrNull { it.findMessage() }

        else -> null
    }
}

/**
 * Represents a client for interacting with a Large Language Model (LLM) provider.
 */
abstract class LLMClient(
    val provider: LLMProvider,
) {
    protected abstract val restClient: HttpClient
    private val modelCache: LLMModelCache = LLMModelCache()
    private val modelsLock = Mutex()

    init {
        log.info("LLMClient initialized for provider: $provider")
    }

    /**
     * Retrieves the list of known models from the cache if the cache is valid.
     *
     * @return Either a list of known models if the cache is valid, or an error if the cache is invalid.
     */
    private fun getCacheModels(): List<LLMModel> = modelCache.getModels()

    /**
     * Checks if the cache of known models is valid based on the last update timestamp.
     *
     * @return true if the cache is valid, false otherwise.
     */
    private fun isCacheValid(): Boolean = modelCache.isValid()

    /**
     * Sets the cache of known models and updates the last update timestamp.
     *
     * @param models The list of known models to set in the cache.
     */
    private fun setCacheModels(models: List<LLMModel>) = modelCache.setModels(models)

    /**
     * Updates the cache of known models if the cache is invalid.
     * If the cache is invalid, it fetches the list of models from the LLM provider and updates the cache.
     * If the cache is valid, it does nothing.
     */
    private suspend fun updateCacheIfNeeded(): LLMResult<List<LLMModel>> {
        if (!isCacheValid()) {
            val models = getModels().onFailure { return failure(it) }
            return success(models)
        }
        return success(getCacheModels())
    }

    /**
     * Checks if the given LLM model is valid for this client.
     * A model is considered valid if it belongs to the same provider and is present in the cache of known models.
     *
     * @param llmModel The LLM model to check for validity.
     * @return a successful result if the model is valid, or an error otherwise.
     */
    private suspend fun isModelValid(llmModel: LLMModel): LLMResult<Unit> {
        if (llmModel.provider != provider) return failure(LLMError.InvalidModel)
        val models = updateCacheIfNeeded().onFailure { return failure(it) }
        if (llmModel !in models) return failure(LLMError.InvalidModel)
        return success(Unit)
    }

    private fun invalidateModel(llmModel: LLMModel) {
        modelCache.removeModel(llmModel)
    }

    /**
     * Executes a request with the HTTP client and maps provider errors to domain errors.
     *
     * Timeouts ([io.ktor.client.plugins.HttpRequestTimeoutException]) are [IOException]s and are
     * therefore mapped to [LLMError.ProviderUnavailable].
     *
     * @param T The type of the expected response body.
     * @param block The block of code to execute with the HTTP client.
     * @return Either a successful result of type T or an LLMError.
     */
    protected suspend inline fun <reified T : Any> useClient(
        crossinline block: suspend HttpClient.() -> HttpResponse,
    ): LLMResult<T> {
        val response =
            try {
                restClient.block()
            } catch (e: IOException) {
                log.error("LLM provider request failed: ${e.message}", e)
                return failure(LLMError.ProviderUnavailable)
            } catch (e: Exception) {
                log.error("LLM provider request failed: ${e.message}", e)
                return failure(LLMError.Unknown)
            }

        if (response.status.isSuccess()) return success(response.body<T>())

        return when (response.status.value) {
            HttpStatusCode.TooManyRequests.value ->
                failure(LLMError.ProviderOverloaded("Too many requests"))

            HttpStatusCode.ServiceUnavailable.value ->
                failure(LLMError.ProviderOverloaded("Service unavailable"))

            in 500..599 ->
                failure(LLMError.ProviderUnavailable)

            else -> {
                val message = response.body<JsonElement>().findMessage() ?: "Unknown error"
                failure(LLMError.ProviderRejected(response.status.value, message))
            }
        }
    }

    /**
     * Retrieves the list of available LLM models from the provider.
     *
     * Candidate models are probed in parallel (bounded by [MAX_PARALLEL_PROBES]) with a real
     * completion request. Only models that return a non-blank answer are kept; any failure
     * (rejection, timeout, overload) or empty answer discards the model.
     *
     * @return A result containing either a list of LLM models or an error.
     */
    suspend fun getModels(force: Boolean = false): LLMResult<List<LLMModel>> = modelsLock.withLock {
        if (isCacheValid() && !force) return@withLock success(getCacheModels())

        val candidates = handleGetModels()
            .onFailure { return@withLock failure(it) }
            .toList()

        val validModels = probeModels(candidates)

        setCacheModels(validModels)
        success(validModels)
    }

    /** Probes all [candidates] concurrently and keeps only those that return a usable answer. */
    private suspend fun probeModels(candidates: List<LLMModel>): List<LLMModel> = coroutineScope {
        val semaphore = Semaphore(MAX_PARALLEL_PROBES)
        candidates
            .map { model -> async { semaphore.withPermit { model to testModel(model) } } }
            .awaitAll()
            .filter { (_, valid) -> valid }
            .map { (model, _) -> model }
    }

    /** Sends a small prompt to verify that [model] can return usable text. */
    private suspend fun testModel(model: LLMModel): Boolean =
        when (val result = handleSendMessage(model, Message.MessageUser("Reply OK", 0))) {
            is Either.Success -> {
                val valid = result.value.content.isNotBlank()
                if (!valid) log.warn(
                    "Model test returned an empty answer for '{}'",
                    model.displayName
                )
                valid
            }

            is Either.Failure -> {
                log.warn("Model test failed for '{}': {}", model.displayName, result.value)
                false
            }
        }

    /**
     * Handles the retrieval of available LLM models from the provider.
     *
     * This function is intended to be implemented by subclasses to handle the specifics of retrieving models from
     * different LLM providers.
     *
     * @return A result containing either a list of LLM models or an error.
     */
    abstract suspend fun handleGetModels(): LLMResult<Flow<LLMModel>>

    /**
     * Sends a message to the specified LLM model and retrieves the response.
     *
     * This function is intended to be implemented by subclasses to handle the specifics of sending messages to
     * different LLM providers.
     *
     * You do not need to ensure that the model is valid or that the cache is updated before calling this function.
     * The public [sendMessage]` function will handle those checks for you.
     *
     * @param llmModel The LLM model to which the message is sent.
     * @param prompt The message to be sent to the LLM model.
     * @param context Optional context for the interaction, which can be used to maintain conversation state.
     * @return A result containing either the interaction with the LLM or an error.
     */
    protected abstract suspend fun handleSendMessage(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: Chat? = null,
    ): LLMResult<Message>

    /**
     * Sends a message to the specified LLM model and retrieves the response.
     *
     * @param llmModel The LLM model to which the message is sent.
     * @param prompt The message to be sent to the LLM model.
     * @param context Optional context for the interaction, which can be used to maintain conversation state.
     * @return A result containing either the interaction with the LLM or an error.
     */
    suspend fun sendMessage(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: Chat? = null,
    ): LLMResult<Message> {
        isModelValid(llmModel).onFailure { return failure(it) }

        // Assert that the message role is valid for the LLM provider
        LLMDomain.checkSender(prompt)

        val result = handleSendMessage(llmModel, prompt, context)
        result.onFailure {
            if (it is LLMError.ProviderRejected) {
                invalidateModel(llmModel)
                return failure(LLMError.InvalidModel)
            }
        }
        return result
    }

    /**
     * Sends a message to the specified LLM model and retrieves the response.
     *
     * @param llmModel The LLM model to which the message is sent.
     * @param prompt The message to be sent to the LLM model.
     * @param context Optional context for the interaction, which can be used to maintain conversation state.
     * @return A result containing either the interaction with the LLM or an error.
     */
    suspend fun sendMessage(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: Message,
    ): LLMResult<Message> {
        return sendMessage(llmModel, prompt, listOf(context))
    }

    /**
     * Sends a message to the specified LLM model and retrieves the response.
     *
     * @param llmModel The LLM model to which the message is sent.
     * @param prompt The message to be sent to the LLM model.
     * @param context Optional context for the interaction, which can be used to maintain conversation state.
     * @return A result containing either the interaction with the LLM or an error.
     */
    suspend fun sendMessage(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: List<Message>,
    ): LLMResult<Message> {
        val newContext = Chat.restore(prompt.chatId, "", context.map { it.content })
            .onFailure { return failure(LLMError.InvalidInput) }

        return sendMessage(llmModel, prompt, newContext)
    }

    /**
     * Streams response deltas from the specified LLM model.
     *
     * @param llmModel The LLM model to which the message is sent.
     * @param prompt The message to be sent to the LLM model.
     * @param context Optional context for the interaction, which can be used to maintain conversation state.
     * Each emitted result contains a response delta or a provider error. Collection starts validation and the request.
     */
    protected abstract fun handleSendMessageStreaming(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: Chat? = null,
    ): Flow<LLMResult<String>>

    /**
     * Streams response deltas from the specified LLM model.
     *
     * @param llmModel The LLM model to which the message is sent.
     * @param prompt The message to be sent to the LLM model.
     * @param context Optional context for the interaction, which can be used to maintain conversation state.
     * @return A cold flow of response deltas or an LLM error.
     */
    fun sendMessageStreaming(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: Chat? = null,
    ): Flow<LLMResult<String>> = flow {
        when (val validity = isModelValid(llmModel)) {
            is Either.Failure -> {
                emit(failure(validity.value))
                return@flow
            }

            is Either.Success -> Unit
        }

        LLMDomain.checkSender(prompt)
        emitAll(handleSendMessageStreaming(llmModel, prompt, context))
    }

    /**
     * Streams response deltas using the given conversation history.
     *
     * @param llmModel The LLM model to which the message is sent.
     * @param prompt The message to be sent to the LLM model.
     * @param context Optional context for the interaction, which can be used to maintain conversation state.
     * @return A cold flow of response deltas or an LLM error.
     */
    fun sendMessageStreaming(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: List<Message>,
    ): Flow<LLMResult<String>> = flow {
        when (val restored = Chat.restore(prompt.chatId, "", context.map { it.content })) {
            is Either.Failure -> {
                emit(failure(LLMError.InvalidInput))
                return@flow
            }

            is Either.Success ->
                emitAll(sendMessageStreaming(llmModel, prompt, restored.value))
        }
    }

    companion object {
        val log: Logger = LoggerFactory.getLogger(LLMClient::class.java)

        /** Max number of model probes in flight at the same time. */
        private const val MAX_PARALLEL_PROBES = 3
    }
}
