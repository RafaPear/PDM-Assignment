package pt.isel.pdm.app.ui.screens.activechat.viewModel.models

import kotlinx.coroutines.CancellationException

internal inline fun <T> catching(onError: (Exception) -> T, block: () -> T): T =
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        onError(e)
    }
