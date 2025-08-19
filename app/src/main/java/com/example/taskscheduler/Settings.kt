package com.example.taskscheduler

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

class SettingsViewModel @Inject constructor(
    private val sharedPreferences: SharedPreferences
) : ViewModel() {
    val serverUrl: StateFlow<String?> = flow {
        val url = sharedPreferences.getString("SERVER_URL", null)
        emit(url)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null
    )

    fun setUrl(newUrl: String) {
        sharedPreferences.edit().putString("SERVER_URL", newUrl).apply()
    }
}