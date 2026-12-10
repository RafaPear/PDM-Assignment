package pt.isel.pdm.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EitherTest {

    // TODO need review
    @Test
    fun either_success_instantiation_holds_correct_value() {
        val result: Either<String, Int> = success(42)

        assertTrue(result is Success)
        assertEquals(42, result.value)
    }

    // TODO need review
    @Test
    fun either_failure_instantiation_holds_correct_value() {
        val result: Either<String, Int> = failure("error message")

        assertTrue(result is NonSuccess)
        assertEquals("error message", result.value)
    }

    // TODO need review
    @Test
    fun fold_executes_onSuccess_branch_when_instance_is_Success() {
        val result: Either<String, Int> = success(100)

        val folded = result.fold(
            onFailure = { "Failed with $it" },
            onSuccess = { "Success with $it" }
        )

        assertEquals("Success with 100", folded)
    }

    // TODO need review
    @Test
    fun fold_executes_onFailure_branch_when_instance_is_NonSuccess() {
        val result: Either<String, Int> = failure("invalid input")

        val folded = result.fold(
            onFailure = { "Failed with $it" },
            onSuccess = { "Success with $it" }
        )

        assertEquals("Failed with invalid input", folded)
    }

    // TODO need review
    @Test
    fun onFailure_extension_returns_fallback_value_on_NonSuccess() {
        val result: Either<String, Int> = failure("something went wrong")

        val value = result.onFailure { -1 }

        assertEquals(-1, value)
    }

    // TODO need review
    @Test
    fun onFailure_extension_returns_contained_value_on_Success() {
        val result: Either<String, Int> = success(42)

        val value = result.onFailure { -1 }

        assertEquals(42, value)
    }
}
