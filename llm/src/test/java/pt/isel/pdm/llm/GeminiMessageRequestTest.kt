package pt.isel.pdm.llm

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pt.isel.pdm.core.Chat
import pt.isel.pdm.llm.request.GeminiMessageRequest
import pt.isel.pdm.utils.Either

class GeminiMessageRequestTest {
    @Test
    fun `request preserves conversation roles and appends the prompt`() {
        val restored = Chat.restore(17, "", listOf("previous question", "previous answer"))
        assertTrue(restored is Either.Success)
        val context = (restored as Either.Success).value

        val appended = context.appendUserMessage("current question")
        assertTrue(appended is Either.Success)
        val prompt = (appended as Either.Success).value.last()

        val json = Json.encodeToString(GeminiMessageRequest.from(prompt, context))

        assertEquals(
            """{"contents":[{"role":"user","parts":[{"text":"previous question"}]},{"role":"model","parts":[{"text":"previous answer"}]},{"role":"user","parts":[{"text":"current question"}]}]}""",
            json,
        )
    }
}
