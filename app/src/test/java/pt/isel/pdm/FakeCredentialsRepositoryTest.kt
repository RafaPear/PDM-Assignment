package pt.isel.pdm

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import pt.isel.pdm.app.adapters.fakes.FakeCredentialsRepository

class FakeCredentialsRepositoryTest {

    // TODO need review
    @Test
    fun get_api_key_returns_initial_value() = runTest {
        val repository = FakeCredentialsRepository(initialKey = "my-key")
        assertEquals("my-key", repository.getApiKey())
    }

    // TODO need review
    @Test
    fun set_api_key_trims_and_stores_key() = runTest {
        val repository = FakeCredentialsRepository()
        repository.setApiKey("   trimmed-key   ")
        assertEquals("trimmed-key", repository.getApiKey())
    }

    // TODO need review
    @Test(expected = IllegalArgumentException::class)
    fun set_api_key_throws_exception_for_blank_key() = runTest {
        val repository = FakeCredentialsRepository()
        repository.setApiKey("   ")
    }

    // TODO need review
    @Test
    fun clear_api_key_resets_key_to_null() = runTest {
        val repository = FakeCredentialsRepository(initialKey = "existing-key")
        repository.clearApiKey()
        assertNull(repository.getApiKey())
    }
}
