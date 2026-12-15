package pt.isel.daw.finalproject.llm

/** API versions supported by the Gemini adapter. */
enum class GeminiApiVersion(
    val version: String,
) {
    V1("v1"),
    V1BETA("v1beta"),
}
