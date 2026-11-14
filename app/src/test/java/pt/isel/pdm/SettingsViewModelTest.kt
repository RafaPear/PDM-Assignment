package pt.isel.pdm

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import pt.isel.pdm.app.adapters.fakes.FakeCredentialsRepository
import pt.isel.pdm.app.ui.screens.SettingsScreenState
import pt.isel.pdm.app.ui.screens.SettingsViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `initial state loads existing api key from repository`() = runTest {
        val repository = FakeCredentialsRepository(initialKey = "my-secret-key")
        val sut = SettingsViewModel(repository = repository)

        advanceUntilIdle()

        val state = sut.state.value
        assertTrue(state is SettingsScreenState.Editing)
        assertEquals("my-secret-key", (state as SettingsScreenState.Editing).apiKey)
    }

    @Test
    fun `updateApiKeyInput updates the editing state`() = runTest {
        val repository = FakeCredentialsRepository()
        val sut = SettingsViewModel(repository = repository)

        advanceUntilIdle()

        sut.updateApiKeyInput("new-key-123")

        val state = sut.state.value
        assertTrue(state is SettingsScreenState.Editing)
        assertEquals("new-key-123", (state as SettingsScreenState.Editing).apiKey)
    }

    @Test
    fun `saveApiKey persists key in repository and transitions to Saved state`() = runTest {
        val repository = FakeCredentialsRepository()
        val sut = SettingsViewModel(repository = repository)
        advanceUntilIdle()

        sut.updateApiKeyInput("valid-gemini-key")
        sut.saveApiKey()
        advanceUntilIdle()

        assertEquals(SettingsScreenState.Saved, sut.state.value)
        assertEquals("valid-gemini-key", repository.getApiKey())
    }
}