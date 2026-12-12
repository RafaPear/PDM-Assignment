package pt.isel.pdm.utils

import kotlin.test.assertEquals
import kotlin.test.fail

fun <R> Either<*, R>.assertFailure() = onSuccess {
    fail("Expected failure but got success with value: $it")
}

fun <L, R> Either<L, R>.assertFailure(expectedError: L) = onSuccess {
    fail("Expected failure but got success with value: $it")
}.onFailure { actualError ->
    assertEquals(expectedError, actualError)
}

fun <R> Either<*, R>.assertSuccess(): R = onSuccess { it }
    .onFailure { fail("Expected success but got failure with value: $it") }

fun <R> Either<*, R>.assertSuccess(expected: R? = null): R = onSuccess { value ->
    if (expected != null) assertEquals(expected, value)
    value
}.onFailure { fail("Expected success but got failure with value: $it") }

fun <R> Either<*, R>.assertSuccess(validator: (R) -> Unit): R = onSuccess { value ->
    validator(value)
    value
}.onFailure { fail("Expected success but got failure with value: $it") }
