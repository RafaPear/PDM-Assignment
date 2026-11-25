package pt.isel.pdm.app.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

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
        Log.v(
            "${this::class.simpleName}",
            "Created: ${this.viewModelScope.coroutineContext}"
        )
    }

    override fun onCleared() {
        Log.v(
            "${this::class.simpleName}",
            "Destroyed ${this.viewModelScope.coroutineContext}"
        )
    }
}
