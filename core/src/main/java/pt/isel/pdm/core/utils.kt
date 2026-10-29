package pt.isel.pdm.core


sealed class Either<out N, out S> {
    class NonSuccess<out N>(val value: N) : Either<N, Nothing>()
    class Success<out S>(val value: S) : Either<Nothing, S>()
}

fun <N> failure(value: N): NonSuccess<N> =
    Either.NonSuccess(value)

fun <S> success(value: S): Success<S> =
    Either.Success(value)

typealias Success<S> = Either.Success<S>
typealias NonSuccess<N> = Either.NonSuccess<N>

inline fun <N, S, R> Either<N, S>.fold(
    onFailure: (N) -> R,
    onSuccess: (S) -> R,
): R = when (this) {
        is NonSuccess -> onFailure(this.value)
        is Success -> onSuccess(this.value)
    }
