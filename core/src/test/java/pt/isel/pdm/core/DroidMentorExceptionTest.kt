package pt.isel.pdm.core

import pt.isel.pdm.core.exception.DroidMentorException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DroidMentorExceptionTest {

    // TODO need review
    @Test
    fun droid_mentor_exception_initialization_with_defaults() {
        val exception = DroidMentorException()

        assertNull(exception.message)
        assertNull(exception.cause)
    }

    // TODO need review
    @Test
    fun droid_mentor_exception_initialization_with_message_and_cause() {
        val cause = IllegalArgumentException("Root cause")
        val exception = DroidMentorException("Custom message", cause)

        assertEquals("Custom message", exception.message)
        assertEquals(cause, exception.cause)
    }
}
