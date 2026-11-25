package pt.isel.pdm.llm

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse

abstract class LLM {
    data class LLMRequest(
        val prompt: String,
        val context: List<String> = emptyList(),
        val images: List<String> = emptyList()
    )

    abstract suspend fun generateResponse(request: LLMRequest): String
    abstract suspend fun systemConfigure(request: LLMRequest): String
}

suspend fun main() {
    val client = HttpClient(CIO)
    val response: HttpResponse = client.get("https://ktor.io/")
    println("Response status: ${response.status}")
    client.close()
}