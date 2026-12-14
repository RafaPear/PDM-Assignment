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
import pt.isel.pdm.core.repository.CredentialsRepository
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun initial_state_starts_in_loading_and_loads_existing_api_key_into_original() = runTest {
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
    fun load_failure_transitions_to_load_error_state() = runTest {
        val error = IOException("Disk read failed")
        val repository = failingRepository(getError = error)
        val sut = SettingsViewModel(repository = repository)

        advanceUntilIdle()

        assertEquals(SettingsScreenState.LoadError(error = error), sut.state.value)
    }

    @Test
    fun on_api_key_change_transitions_from_original_to_modified_with_save_enabled_when_valid() =
        runTest {
            val repository = FakeCredentialsRepository()
            val sut = SettingsViewModel(repository = repository)
            advanceUntilIdle()

            sut.onApiKeyChange("new-key-123")

            assertEquals(SettingsScreenState.Modified(apiKey = "new-key-123"), sut.state.value)
            assertTrue(sut.state.value.isSaveEnabled)
        }

    @Test
    fun on_api_key_change_with_blank_input_transitions_to_invalid_modified_with_save_disabled() =
        runTest {
            val repository = FakeCredentialsRepository(initialKey = "existing-key")
            val sut = SettingsViewModel(repository = repository)
            advanceUntilIdle()

            sut.onApiKeyChange("   ")

            assertEquals(SettingsScreenState.Modified(apiKey = "   "), sut.state.value)
            assertFalse(sut.state.value.isSaveEnabled)
            assertTrue(sut.state.value.isValidationFeedbackVisible)
        }

    @Test
    fun on_api_key_change_reverting_to_valid_initial_value_transitions_back_to_original() =
        runTest {
            val repository = FakeCredentialsRepository(initialKey = "initial-key")
            val sut = SettingsViewModel(repository = repository)
            advanceUntilIdle()

            sut.onApiKeyChange("changed-key")
            assertTrue(sut.state.value is SettingsScreenState.Modified)

            sut.onApiKeyChange("initial-key")
            assertEquals(SettingsScreenState.Original(apiKey = "initial-key"), sut.state.value)
        }

    @Test
    fun on_api_key_change_reverting_to_empty_initial_value_stays_in_modified() = runTest {
        val repository = FakeCredentialsRepository()
        val sut = SettingsViewModel(repository = repository)
        advanceUntilIdle()

        sut.onApiKeyChange("temp-key")
        sut.onApiKeyChange("")

        assertEquals(SettingsScreenState.Modified(apiKey = ""), sut.state.value)
        assertTrue(sut.state.value.isValidationFeedbackVisible)
    }

    @Test
    fun on_save_persists_trimmed_key_and_transitions_through_saving_to_original_with_confirmation() =
        runTest {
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
    fun on_save_failure_transitions_to_save_error_and_dismiss_restores_original() = runTest {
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

        override suspend fun getSelectedModel(): String? = null

        override suspend fun setSelectedModel(modelName: String) = Unit

        override suspend fun getSelectedProvider(): String? = null

        override suspend fun setSelectedProvider(providerName: String) = Unit
    }
}