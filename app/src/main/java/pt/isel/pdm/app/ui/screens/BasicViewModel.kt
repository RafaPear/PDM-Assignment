package pt.isel.pdm.app.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel

abstract class BasicViewModel : ViewModel() {
    init {
        Log.v("${this::class.simpleName}", "Created")
    }

    override fun onCleared() {
        Log.v("${this::class.simpleName}", "Destroyed")
    }
}