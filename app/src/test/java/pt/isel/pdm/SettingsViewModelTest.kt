package pt.isel.pdm

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import pt.isel.pdm.app.adapters.fakes.FakeCredentialsRepository
import pt.isel.pdm.app.ui.screens.settings.SettingsScreenState
import pt.isel.pdm.app.ui.screens.settings.SettingsViewModel
import pt.isel.pdm.core.repositorys.CredentialsRepository
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `initial state starts in Loading and loads existing api key into Original`() = runTest {
        val repository = FakeCredentialsRepository(initialKey = "my-secret-key")
        val sut = SettingsViewModel(repository = repository)

        assertEquals(SettingsScreenState.Loading, sut.state.value)

        advanceUntilIdle()

        assertEquals(
            SettingsScreenState.Original(apiKey = "my-secret-key"),
            sut.state.value
        )
    }

    @Test
    fun `load failure transitions to LoadError`() = runTest {
        val error = IOException("Disk read failed")
        val repository = failingRepository(getError = error)
        val sut = SettingsViewModel(repository = repository)

        advanceUntilIdle()

        assertEquals(SettingsScreenState.LoadError(error = error), sut.state.value)
    }

    @Test
    fun `onApiKeyChange transitions from Original to Modified with save enabled when valid`() = runTest {
        val repository = FakeCredentialsRepository()
        val sut = SettingsViewModel(repository = repository)
        advanceUntilIdle()

        sut.onApiKeyChange("new-key-123")

        assertEquals(SettingsScreenState.Modified(apiKey = "new-key-123"), sut.state.value)
        assertTrue(sut.state.value.isSaveEnabled)
    }

    @Test
    fun `onApiKeyChange with blank input transitions to invalid Modified with save disabled`() = runTest {
        val repository = FakeCredentialsRepository(initialKey = "existing-key")
        val sut = SettingsViewModel(repository = repository)
        advanceUntilIdle()

        sut.onApiKeyChange("   ")

        assertEquals(SettingsScreenState.Modified(apiKey = "   "), sut.state.value)
        assertFalse(sut.state.value.isSaveEnabled)
        assertTrue(sut.state.value.isValidationFeedbackVisible)
    }

    @Test
    fun `onApiKeyChange reverting to valid initial value transitions back to Original`() = runTest {
        val repository = FakeCredentialsRepository(initialKey = "initial-key")
        val sut = SettingsViewModel(repository = repository)
        advanceUntilIdle()

        sut.onApiKeyChange("changed-key")
        assertTrue(sut.state.value is SettingsScreenState.Modified)

        sut.onApiKeyChange("initial-key")
        assertEquals(SettingsScreenState.Original(apiKey = "initial-key"), sut.state.value)
    }

    @Test
    fun `onApiKeyChange reverting to empty initial value stays in Modified`() = runTest {
        val repository = FakeCredentialsRepository()
        val sut = SettingsViewModel(repository = repository)
        advanceUntilIdle()

        sut.onApiKeyChange("temp-key")
        sut.onApiKeyChange("")

        assertEquals(SettingsScreenState.Modified(apiKey = ""), sut.state.value)
        assertTrue(sut.state.value.isValidationFeedbackVisible)
    }

    @Test
    fun `onSave persists trimmed key and transitions through Saving to Original with confirmation`() = runTest {
        val repository = FakeCredentialsRepository()
        val sut = SettingsViewModel(repository = repository)
        advanceUntilIdle()

        sut.onApiKeyChange("  valid-gemini-key  ")
        sut.onSave()

        assertEquals(
            SettingsScreenState.Saving(apiKey = "  valid-gemini-key  "),
            sut.state.value
        )

        advanceUntilIdle()

        assertEquals(
            SettingsScreenState.Original(
                apiKey = "valid-gemini-key",
                showSaveConfirmation = true
            ),
            sut.state.value
        )
        assertEquals("valid-gemini-key", repository.getApiKey())

        sut.onSaveConfirmationShown()

        assertEquals(
            SettingsScreenState.Original(
                apiKey = "valid-gemini-key",
                showSaveConfirmation = false
            ),
            sut.state.value
        )
    }

    @Test
    fun `onSave failure transitions to SaveError and dismiss restores Original`() = runTest {
        val error = IOException("Disk write failed")
        val repository = failingRepository(initialKey = "old-key", setError = error)
        val sut = SettingsViewModel(repository = repository)
        advanceUntilIdle()

        sut.onApiKeyChange("new-key")
        sut.onSave()
        advanceUntilIdle()

        assertEquals(
            SettingsScreenState.SaveError(error = error, apiKey = "new-key"),
            sut.state.value
        )

        sut.onSaveErrorDismissed()

        assertEquals(SettingsScreenState.Original(apiKey = "old-key"), sut.state.value)
    }

    private fun failingRepository(
        initialKey: String? = null,
        getError: IOException? = null,
        setError: IOException? = null
    ): CredentialsRepository = object : CredentialsRepository {
        override suspend fun getApiKey(): String? {
            if (getError != null) throw getError
            return initialKey
        }

        override suspend fun setApiKey(apiKey: String) {
            if (setError != null) throw setError
        }

        override suspend fun clearApiKey() = Unit
    }
}