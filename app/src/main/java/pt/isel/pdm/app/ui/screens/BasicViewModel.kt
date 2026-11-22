package pt.isel.pdm.app.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel

enum class Severity {
    INFO,
    WARNING,
    CRITICAL,
}

interface AppError {
    val message: String
    val severity: Severity get() = Severity.CRITICAL
}

abstract class BasicViewModel : ViewModel() {
    init {
        runCatching { Log.v("${this::class.simpleName}", "Created") }
    }

    override fun onCleared() {
        runCatching { Log.v("${this::class.simpleName}", "Destroyed") }
    }
}
