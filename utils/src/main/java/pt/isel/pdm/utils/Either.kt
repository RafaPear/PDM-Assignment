package pt.isel.pdm.utils

sealed class Either<out L, out R> {
    data class Failure<out L>(
        val value: L,
    ) : Either<L, Nothing>()

    data class Success<out R>(
        val value: R,
    ) : Either<Nothing, R>()
}

// Functions for when using Either to represent success or failure
fun <R> success(value: R): Either.Success<R> = Either.Success(value)

fun success(): Either.Success<Unit> = Either.Success(Unit)

fun <L> failure(error: L) = Either.Failure(error)

/**
 * Executes the given [block] if this is a [Either.Failure] and returns the result of the block.
 * If this is a [Either.Success], it returns the success value.
 *
 * @param block the block to execute if this is a [Either.Failure]
 * @return the result of the block if this is a [Either.Failure], or the success value if this is a [Either.Success]
 */
inline fun <L, R> Either<L, R>.onFailure(block: (L) -> R): R = when (this) {
    is Either.Failure -> block(value)
    is Either.Success -> value
}

/**
 * Executes the given [block] if this is a [Either.Success] and returns a new [Either] with the result of the block.
 * If this is a [Either.Failure], it returns the failure value.
 *
 * @param block the block to execute if this is a [Either.Success]
 * @return a new [Either] with the result of the block if this is a [Either.Success], or the failure value if this is a [Either.Failure]
 */
inline fun <L, R, N> Either<L, R>.onSuccess(block: (R) -> N): Either<L, N> = when (this) {
    is Either.Failure -> failure(value)
    is Either.Success -> success(block(value))
}

/**
 * Executes the given [block] if this is a [Either.Success] and returns a new [Either] with the result of the block.
 * If this is a [Either.Failure], it returns the failure value.
 *
 * @param block the block to execute if this is a [Either.Success]
 * @return a new [Either] with the result of the block if this is a [Either.Success], or the failure value if this is a [Either.Failure]
 */
inline fun <L, R : Any> Either<L, R?>.onNull(block: () -> R): Either<L, R> = when (this) {
    is Either.Failure -> this
    is Either.Success -> success(value ?: block())
}
