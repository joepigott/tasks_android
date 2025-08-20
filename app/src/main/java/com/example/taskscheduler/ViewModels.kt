package com.example.taskscheduler

import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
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
        if (!newUrl.endsWith('/')) {
            val newUrl = "$newUrl/"
        }

        sharedPreferences.edit().putString("SERVER_URL", newUrl).apply()
    }
}

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    private val _completed = MutableStateFlow<List<Task>>(emptyList())
    val completed: StateFlow<List<Task>> = _completed.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _activeID = MutableStateFlow(-1)
    val activeID: StateFlow<Int> = _activeID

    init {
        fetchTasks()
    }

    private fun fetchTasks() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val (tasks, completed) = repository.getTasks()
                _tasks.value = tasks
                _completed.value = completed
                _activeID.value = repository.getActiveID()
                Log.d("TasksViewModel", "Data successfully fetched")
            } catch (e: Exception) {
                Log.e("TasksViewModel", "Network request failed: $e")
            } finally {
                _isLoading.value = false
                Log.d("TasksViewModel", "Loading state switched to false")
            }
        }
    }

    fun refreshTasks() {
        fetchTasks()
    }
}