package pt.isel.pdm.llm

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.preparePost
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.readLine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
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
import pt.isel.pdm.llm.response.GeminiGenerateContentResponse
import pt.isel.pdm.llm.response.GeminiModelListResponse
import pt.isel.pdm.utils.failure
import pt.isel.pdm.utils.onFailure
import pt.isel.pdm.utils.success
import java.io.IOException

class GeminiLLMClient(
    apiKey: String,
) : LLMClient(LLMProvider.GEMINI) {
    override val restClient = createRestClient(apiKey)

    override suspend fun handleGetModels(): LLMResult<Flow<LLMModel>> {
        val response = useClient<GeminiModelListResponse> {
            get(MODELS_ENDPOINT)
        }.onFailure { return failure(it) }

        val models = response.models
            .filter { model -> isSupportedModelName(model.name) }
            .map { model ->
                LLMModel(LLMProvider.GEMINI, model.name.removePrefix("models/"), model.displayName)
            }

        return success(flowOf(*models.toTypedArray()))
    }

    private fun isSupportedModelName(name: String): Boolean {
        if (MODEL_VALID_NAMES.any { it !in name }) return false
        if (MODEL_INVALID_NAMES.any { it in name }) return false
        return MODEL_INVALID_TYPES.none { it in name }
    }

    override suspend fun handleSendMessage(
        llmModel: LLMModel,
        prompt: Message,
        context: Chat?,
    ): LLMResult<Message> {
        val response = useClient<GeminiGenerateContentResponse> {
            post(generateContentUrl(llmModel)) {
                contentType(ContentType.Application.Json)
                setBody(GeminiMessageRequest.from(prompt, context))
            }
        }.onFailure { return failure(it) }

        val answer = response.candidates
            .flatMap { it.content.parts }
            .mapNotNull { it.text }
            .joinToString("\n")

        return LLMDomain.buildAssistantMessage(prompt, answer)
    }

    override fun handleSendMessageStreaming(
        llmModel: LLMModel,
        prompt: Message,
        context: Chat?,
    ): Flow<LLMResult<String>> = flow {
        try {
            streamGeminiResponse(llmModel, prompt, context)
        } catch (e: IOException) {
            log.error("Gemini streaming request failed: ${e.message}", e)
            emit(failure(LLMError.ProviderUnavailable))
        }
    }

    private suspend fun FlowCollector<LLMResult<String>>.streamGeminiResponse(
        llmModel: LLMModel,
        prompt: Message,
        context: Chat?,
    ) {
        val response = restClient.preparePost(generateContentUrl(llmModel, streaming = true)) {
            contentType(ContentType.Application.Json)
            setBody(GeminiMessageRequest.from(prompt, context))
        }.execute()

        if (!response.status.isSuccess()) {
            emit(failure(errorForStatus(response.status)))
            return
        }

        streamEvents(response.bodyAsChannel())
    }

    private suspend fun FlowCollector<LLMResult<String>>.streamEvents(
        channel: io.ktor.utils.io.ByteReadChannel,
    ) {
        val eventData = StringBuilder()
        while (true) {
            val line = channel.readLine() ?: break
            if (line.isBlank()) {
                emitEvent(eventData)
            } else {
                appendEventData(line, eventData)
            }
        }
        emitEvent(eventData)
    }

    private fun appendEventData(line: String, eventData: StringBuilder) {
        if (!line.startsWith("data:")) return
        if (eventData.isNotEmpty()) eventData.append('\n')
        eventData.append(line.removePrefix("data:").trimStart())
    }

    private suspend fun FlowCollector<LLMResult<String>>.emitEvent(eventData: StringBuilder) {
        val data = eventData.toString().trim()
        eventData.clear()
        if (data.isEmpty() || data == "[DONE]") return

        val chunk = JSON.decodeFromString<GeminiGenerateContentResponse>(data)
            .candidates
            .flatMap { it.content.parts }
            .mapNotNull { it.text }
            .joinToString("\n")

        if (chunk.isNotEmpty()) emit(success(chunk))
    }

    private fun generateContentUrl(model: LLMModel, streaming: Boolean = false): String {
        val operation =
            if (streaming) STREAM_GENERATE_CONTENT_ENDPOINT
            else GENERATE_CONTENT_ENDPOINT
        return "$MODELS_ENDPOINT/${model.name}:$operation"
    }

    private fun errorForStatus(status: HttpStatusCode): LLMError = when (status.value) {
        HttpStatusCode.TooManyRequests.value ->
            LLMError.ProviderOverloaded("Too many requests")

        HttpStatusCode.ServiceUnavailable.value ->
            LLMError.ProviderOverloaded("Service unavailable")

        in 500..599 -> LLMError.ProviderUnavailable
        else -> LLMError.ProviderRejected(status.value)
    }

    companion object {
        private fun createRestClient(apiKey: String): HttpClient {
            require(apiKey.isNotBlank()) { "Gemini API key must not be blank" }
            return HttpClient(CIO) {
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

        private const val API_VERSION = "v1beta"
        private const val BASE_URL = "https://generativelanguage.googleapis.com/$API_VERSION/"
        private const val API_KEY_HEADER = "x-goog-api-key"
        private const val MODELS_ENDPOINT = "models"
        private const val GENERATE_CONTENT_ENDPOINT = "generateContent"
        private const val STREAM_GENERATE_CONTENT_ENDPOINT = "streamGenerateContent?alt=sse"
        private val MODEL_VALID_NAMES = listOf("gemini", "flash", "3")
        private val MODEL_INVALID_NAMES =
            listOf("embedding", "image", "audio", "tts", "preview", "pro")
        private val MODEL_INVALID_TYPES = listOf("embedContent", "predict", "generateAnswer")
        private val JSON = Json { ignoreUnknownKeys = true }
        private val log = LoggerFactory.getLogger(GeminiLLMClient::class.java)
    }
}
