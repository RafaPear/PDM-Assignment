package pt.isel.pdm.core.exception

open class DroidMentorException(
    val errorCode: String = "INTERNAL_ERROR",
    val description: String,
    cause: Throwable? = null,
) : Exception(description, cause) {

    val origin: String
        get() = stackTrace
            .firstOrNull {
                it.className != DroidMentorException::class.java.name
            }
            ?.let {
                "${it.className}.${it.methodName}:${it.lineNumber}"
            } ?: "Unknown"
}