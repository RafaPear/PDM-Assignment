package pt.isel.pdm.core.llm

import pt.isel.pdm.utils.Either

/**
 * Represents the result of an operation with a Large Language Model (LLM) provider.
 * It can either be a successful result containing a value of type [T] or an [LLMError].
 */
typealias LLMResult<T> = Either<LLMError, T>

/**
 * Represents an error that can occur when interacting with a LLM provider.
 *
 * There are 2 types of faults that can occur when interacting with a LLM provider:
 * 1. PROVIDER: The error is caused by the LLM provider, such as an invalid API key or rate limit exceeded.
 * 2. USER: The error is caused by the user, such as an invalid model or invalid input.
 */
sealed interface LLMError {
    /**
     * Represents an invalid model error that occurred when interacting with a LLM provider.
     *
     * Fault: USER
     */
    data object InvalidModel : LLMError

    /**
     * Represents an invalid provider error that occurred when interacting with a LLM provider.
     * This error indicates that the specified provider is not recognized or supported.
     *
     * Fault: USER
     */
    data object InvalidProvider : LLMError

    /**
     * Represents an invalid input error that occurred when interacting with a LLM provider.
     * This error indicates that the input provided to the LLM provider is invalid or malformed.
     *
     * Fault: USER
     */
    data object InvalidInput : LLMError

    /**
     * Represents a server unavailable error that occurred when interacting with a LLM provider.
     * This error indicates that the server is currently unavailable and cannot process the request.
     *
     * Fault: PROVIDER
     */
    data object ProviderUnavailable : LLMError

    /**
     * Represents a server overload error that occurred when interacting with a LLM provider.
     * This error indicates that the server is currently overloaded and cannot process the request.
     *
     * Fault: PROVIDER
     */
    data class ProviderOverloaded(
        val message: String,
    ) : LLMError

    /**
     * Represents a provider rejected error that occurred when interacting with a LLM provider.
     * This error indicates that the provider rejected the request.
     *
     * Fault: PROVIDER
     */
    data class ProviderRejected(val status: Int, val message: String) : LLMError

    /**
     * Represents an empty response error that occurred when interacting with a LLM provider.
     * This error indicates that the provider returned an empty response.
     *
     * Fault: PROVIDER
     */
    data object EmptyResponse : LLMError

    data object Unknown : LLMError
}
