package pt.isel.pdm.llm

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.Message
import pt.isel.pdm.core.llm.LLMClient
import pt.isel.pdm.core.llm.LLMDomain
import pt.isel.pdm.core.llm.LLMError
import pt.isel.pdm.core.llm.LLMModel
import pt.isel.pdm.core.llm.LLMProvider
import pt.isel.pdm.core.llm.LLMResult
import pt.isel.pdm.llm.request.GeminiMessageRequest
import pt.isel.pdm.llm.response.GeminiInteractionResponse
import pt.isel.pdm.llm.response.GeminiModelListResponse
import pt.isel.pdm.utils.failure
import pt.isel.pdm.utils.onFailure
import pt.isel.pdm.utils.success
import java.io.IOException

/**
 * Gemini REST adapter (Ktor), aligned with the Spring backend client.
 *
 * Uses the `interactions` API: the model travels in the request body and the
 * response is parsed from `steps` (type `model_output`, content type `text`).
 *
 * Streaming is not real yet: it performs one regular call and emits the whole
 * answer as a single chunk, exactly like the Spring implementation.
 */
class GeminiLLMClient(
    apiKey: String,
) : LLMClient(LLMProvider.GEMINI) {
    override val restClient = createRestClient(apiKey)

    /** Fetches Gemini's model catalogue and keeps candidates matching the supported name rules. */
    override suspend fun handleGetModels(): LLMResult<Flow<LLMModel>> {
        val response = useClient<GeminiModelListResponse> {
            get(MODELS_ENDPOINT)
        }.onFailure { return failure(it) }

        val models = response.models
            .map { LLMModel(LLMProvider.GEMINI, it.name, it.displayName) }
            .filter { isSupportedModel(it) }

        return success(flowOf(*models.toTypedArray()))
    }

    /** Local name filters; same rules as the Spring client. */
    private fun isSupportedModel(model: LLMModel): Boolean {
        if (MODEL_VALID_NAMES.any { it !in model.name }) return false
        if (MODEL_INVALID_NAMES.any { it in model.name }) return false
        return MODEL_INVALID_TYPES.none { it in model.name }
    }

    /** Sends one non-streaming interaction and wraps the text answer as an assistant message. */
    override suspend fun handleSendMessage(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: Chat?,
    ): LLMResult<Message> {
        val answer = generate(llmModel, prompt, context)
            .onFailure { return failure(it) }

        return LLMDomain.buildAssistantMessage(prompt, answer)
    }

    /** Fake streaming: one regular interaction, emitted as a single chunk. */
    override fun handleSendMessageStreaming(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: Chat?,
    ): Flow<LLMResult<String>> = flow {
        try {
            emit(generate(llmModel, prompt, context))
        } catch (e: IOException) {
            log.error("Gemini request failed: ${e.message}", e)
            emit(failure(LLMError.ProviderUnavailable))
        }
    }

    /** Sends one interaction and extracts the text output steps. */
    private suspend fun generate(
        llmModel: LLMModel,
        prompt: Message.MessageUser,
        context: Chat?,
    ): LLMResult<String> {
        val request = GeminiMessageRequest.from(llmModel, prompt, context)

        val response = useClient<GeminiInteractionResponse> {
            post(GENERATE_ENDPOINT) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }.onFailure { return failure(it) }

        // Gemini returns a lot of information. Currently, we only care about TEXT.
        // See: https://aistudio.google.com/api-reference/interactions-api/create-interaction?codelanguage=rest
        val answer = response.steps
            .asSequence()
            .filter { it.type == "model_output" }
            .flatMap { it.content }
            .filter { it.type == "text" }
            .mapNotNull { it.text }
            .joinToString("\n")

        return success(answer)
    }

    companion object {
        private fun createRestClient(apiKey: String): HttpClient {
            require(apiKey.isNotBlank()) { "Gemini API key must not be blank" }
            return HttpClient(CIO) {
                install(HttpTimeout) {
                    connectTimeoutMillis = 10_000
                    requestTimeoutMillis = 60_000
                    socketTimeoutMillis = 60_000
                }
                install(ContentNegotiation) {
                    json(JSON)
                }
                expectSuccess = false
                defaultRequest {
                    url(BASE_URL)
                    header(API_KEY_HEADER, apiKey)
                }
            }
        }

        // -- HEADERS --
        private const val API_KEY_HEADER = "x-goog-api-key"

        // -- ENDPOINTS (relative to BASE_URL, which ends with '/') --
        private const val MODELS_ENDPOINT = "models"
        private const val GENERATE_ENDPOINT = "interactions"

        // -- BASE URL --
        private const val API_VERSION = "v1beta"
        private const val BASE_URL = "https://generativelanguage.googleapis.com/$API_VERSION/"

        // -- VALID MODELS --
        private val MODEL_VALID_NAMES = listOf("gemini", "flash", "3")
        private val MODEL_INVALID_NAMES =
            listOf("embedding", "image", "audio", "tts", "preview", "pro")
        private val MODEL_INVALID_TYPES = listOf("embedContent", "predict", "generateAnswer")

        // encodeDefaults: kotlinx.serialization omits default values, but Gemini requires e.g. "type": "text".
        // explicitNulls = false: do not send "field": null.
        private val JSON = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            explicitNulls = false
        }
        private val log = LoggerFactory.getLogger(GeminiLLMClient::class.java)
    }
}
