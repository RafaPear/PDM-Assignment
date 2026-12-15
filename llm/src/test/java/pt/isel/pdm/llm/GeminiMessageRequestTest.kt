package pt.isel.pdm.llm

import kotlinx.coroutines.runBlocking
import org.junit.Test
import pt.isel.pdm.core.Message
import pt.isel.pdm.utils.onFailure
import kotlin.test.DefaultAsserter.fail

class GeminiMessageRequestTest {
    @Test
    fun test() = runBlocking {
        val client = GeminiLLMClient("AQ.Ab8RN6L1UqTWKgQwpdBXWFko_LgJCcuxdWZM5LWzfz-wmywBjA")
        val model = client.getModels().onFailure { fail(it.toString()) }
            .also { println("Retrieved models: $it") }
            .first()

        val prompt = Message.MessageUser("ola", 0)

        val response = client.sendMessage(model, prompt)

        println(response)
    }
}
