package com.example.taskscheduler

import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.time.Duration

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
        sharedPreferences.edit { putString("SERVER_URL", newUrl) }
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

    private val _serverStatus = MutableStateFlow<Boolean?>(null)
    val serverStatus: StateFlow<Boolean?> = _serverStatus.asStateFlow()

    private val _priority = MutableStateFlow<PriorityAlgorithm?>(null)
    val priority: StateFlow<PriorityAlgorithm?> = _priority

    private val _snackbarEvent = MutableSharedFlow<SnackbarEvent>()
    val snackbarEvent: SharedFlow<SnackbarEvent> = _snackbarEvent

    init {
        fetchTasks()
        startStatusPolling()
        fetchPriority()
    }

    private fun fetchTasks() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val (tasks, completed) = repository.getTasks()
                _tasks.value = tasks
                _completed.value = completed
                _activeID.value = repository.getActiveID()
            } catch (e: Exception) {
                Log.e("TasksViewModel", "Network request failed: $e")
                _snackbarEvent.emit(SnackbarEvent("Unable to retrieve tasks", true))
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun fetchPriority() {
        viewModelScope.launch {
            try {
                _priority.value = repository.getPriority()
            } catch (e: Exception) {
                Log.e("TasksViewModel", "$e")
                _snackbarEvent.emit(SnackbarEvent("Unable to fetch priority", true))
            }
        }
    }

    private fun startStatusPolling() {
        viewModelScope.launch {
            while (true) {
                getStatus()
                delay(2_500)
            }
        }
    }

    private fun getStatus() {
        viewModelScope.launch {
            try {
                _serverStatus.value = repository.getStatus()
            } catch (e: Exception) {
                Log.e("TasksViewModel", "$e")
                _serverStatus.value = null
            }
        }
    }

    fun refreshTasks() {
        fetchTasks()
    }

    fun deleteTask(id: Int) {
        val updatedTasks = _tasks.value.filter { it.id != id }
        _tasks.value = updatedTasks

        viewModelScope.launch {
            try {
                repository.deleteTask(id)
                _snackbarEvent.emit(SnackbarEvent("Task deleted", false))
            } catch (e: Exception) {
                Log.e("TasksViewModel", "$e")
                _snackbarEvent.emit(SnackbarEvent("Unable to delete task", true))
                refreshTasks()
            }
        }
    }

    fun completeTask(task: Task) {
        val updatedCompleted = _completed.value + task
        _completed.value = updatedCompleted

        val updatedTasks = _tasks.value.filter { it.id != task.id }
        _tasks.value = updatedTasks

        viewModelScope.launch {
            try {
                repository.complete(task.id)
                _snackbarEvent.emit(SnackbarEvent("Task marked as complete", false))
            } catch (e: Exception) {
                Log.e("TasksViewModel", "$e")
                _snackbarEvent.emit(SnackbarEvent("Unable to mark task as complete", true))
                refreshTasks()
            }
        }
    }

    fun deleteCompleted(id: Int) {
        val updatedCompleted = _completed.value.filter { it.id != id }
        _completed.value = updatedCompleted

        viewModelScope.launch {
            try {
                repository.deleteCompleted(id)
                _snackbarEvent.emit(SnackbarEvent("Task deleted", false))
            } catch (e: Exception) {
                Log.e("TasksViewModel", "$e")
                _snackbarEvent.emit(SnackbarEvent("Unable to delete task", true))
                refreshTasks()
            }
        }
    }

    fun updateTitle(id: Int, newTitle: String) {
        viewModelScope.launch {
            try {
                repository.updateTitle(id, newTitle)
                _snackbarEvent.emit(SnackbarEvent("Task updated", false))
            } catch (e: Exception) {
                Log.e("TasksViewModel", "$e")
                _snackbarEvent.emit(SnackbarEvent("Unable to update task", true))
            } finally {
                refreshTasks()
            }
        }
    }

    fun updateDeadline(id: Int, newDeadline: LocalDateTime) {
        viewModelScope.launch {
            try {
                repository.updateDeadline(id, newDeadline)
                _snackbarEvent.emit(SnackbarEvent("Task updated", false))
            } catch (e: Exception) {
                Log.e("TasksViewModel", "$e")
                _snackbarEvent.emit(SnackbarEvent("Unable to update task", true))
            } finally {
                refreshTasks()
            }
        }
    }

    fun updateDuration(id: Int, newDuration: Duration) {
        viewModelScope.launch {
            try {
                repository.updateDuration(id, newDuration)
                _snackbarEvent.emit(SnackbarEvent("Task updated", false))
            } catch (e: Exception) {
                Log.e("TasksViewModel", "$e")
                _snackbarEvent.emit(SnackbarEvent("Unable to update task", true))
            } finally {
                refreshTasks()
            }
        }
    }

    fun updatePriority(id: Int, newPriority: PriorityLevel) {
        viewModelScope.launch {
            try {
                repository.updatePriority(id, newPriority)
                _snackbarEvent.emit(SnackbarEvent("Task updated", false))
            } catch (e: Exception) {
                Log.e("TasksViewModel", "$e")
                _snackbarEvent.emit(SnackbarEvent("Unable to update task", true))
            } finally {
                refreshTasks()
            }
        }
    }

    fun addTask(newTask: NaiveTask) {
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        val deadline = newTask.deadline.format(dateFormatter)
        val duration = listOf(newTask.duration.inWholeSeconds.toInt(), 0)

        val newNetworkTask = NaiveNetworkTask(
            title = newTask.title,
            deadline = deadline,
            duration = duration,
            priority = newTask.priority
        )

        viewModelScope.launch {
            try {
                repository.addTask(newNetworkTask)
                _snackbarEvent.emit(SnackbarEvent("Task added", false))
            } catch (e: Exception) {
                Log.e("TasksViewModel", "$e")
                _snackbarEvent.emit(SnackbarEvent("Unable to add task", true))
            } finally {
                refreshTasks()
            }
        }
    }

    fun setStatus(enabled: Boolean) {
        viewModelScope.launch {
            try {
                repository.setStatus(enabled)
                _snackbarEvent.emit(SnackbarEvent("Scheduler ${if (enabled) "enabled" else "disabled"}", false))
            } catch (e: Exception) {
                Log.e("TasksViewModel", "$e")
                _snackbarEvent.emit(SnackbarEvent("Unable to ${if (enabled) "enable" else "disable"} scheduler", true))
            } finally {
                getStatus()
            }
        }
    }

    fun setPriorityAlgorithm(priority: PriorityAlgorithm) {
        viewModelScope.launch {
            try {
                repository.setPriority(priority)
                _snackbarEvent.emit(SnackbarEvent("Scheduler priority set to $priority", false))
            } catch (e: Exception) {
                Log.e("TasksViewModel", "$e")
                _snackbarEvent.emit(SnackbarEvent("Unable to set scheduler priority", true))
            } finally {
                fetchPriority()
            }
        }
    }
}

data class SnackbarEvent(
    val message: String,
    val isError: Boolean,
)