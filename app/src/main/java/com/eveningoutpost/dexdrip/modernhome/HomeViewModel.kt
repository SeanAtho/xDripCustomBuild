package com.eveningoutpost.dexdrip.modernhome

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Fork: keeps the new home screen's snapshot of xDrip's state current. */
class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val _snapshot = MutableStateFlow<HomeSnapshot?>(null)
    val snapshot: StateFlow<HomeSnapshot?> = _snapshot.asStateFlow()

    private var ticker: Job? = null

    /** Refresh now and every [REFRESH_MS] while the screen is showing. */
    fun start() {
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (true) {
                refreshNow()
                delay(REFRESH_MS)
            }
        }
    }

    fun stop() {
        ticker?.cancel()
        ticker = null
    }

    fun refresh() {
        viewModelScope.launch { refreshNow() }
    }

    private suspend fun refreshNow() {
        val loaded = withContext(Dispatchers.IO) {
            try {
                HomeRepository.load(getApplication())
            } catch (e: Exception) {
                android.util.Log.e("ModernHome", "Could not load the home screen", e)
                null
            }
        }
        if (loaded != null) _snapshot.value = loaded
    }

    companion object {
        private const val REFRESH_MS = 15_000L
    }
}
