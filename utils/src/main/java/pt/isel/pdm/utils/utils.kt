package pt.isel.pdm.utils

fun <N> failure(value: N): NonSuccess<N> =
    NonSuccess(value)

fun <S> success(value: S): Success<S> =
    Success(value)

inline fun <N, S, R> Either<N, S>.fold(
    onFailure: (N) -> R,
    onSuccess: (S) -> R,
): R = when (this) {
    is NonSuccess -> onFailure(this.value)
    is Success -> onSuccess(this.value)
}

inline fun <N, S> Either<N, S>.onFailure(
    onFailure: (N) -> S,
): S = when (this) {
    is NonSuccess -> onFailure(this.value)
    is Success -> this.value
}