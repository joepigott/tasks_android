package com.example.taskscheduler

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlin.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.DurationUnit
import kotlin.time.toDuration

data class Task(
    val id: Int,
    val title: String,
    val deadline: LocalDateTime,
    val duration: Duration,
    val priority: PriorityLevel
)

data class NaiveTask(
    val title: String,
    val deadline: LocalDateTime,
    val duration: Duration,
    val priority: PriorityLevel
)

@Singleton
class TaskRepository @Inject constructor(
    private val apiService: TaskApiService
) {
    private fun NetworkTask.toTask(): Task {
        val parsedDeadline = LocalDateTime.parse(deadline)
        val parsedDuration = duration.first().toDuration(DurationUnit.SECONDS)

        return Task(id, title, parsedDeadline, parsedDuration, priority)
    }

    suspend fun getTasks(): Pair<List<Task>, List<Task>> {
        val response = apiService.get()
        val tasks = response.tasks.map { it.toTask() }
        val completed = response.completed.map { it.toTask() }

        return Pair(tasks, completed)
    }

    suspend fun getActiveID(): Int {
        val active = apiService.active()
        return active.id
    }

    suspend fun getStatus(): Boolean {
        return apiService.status()
    }

    suspend fun deleteTask(id: Int) {
        apiService.delete(id)
    }

    suspend fun complete(id: Int) {
        apiService.complete(id)
    }

    suspend fun deleteCompleted(id: Int) {
        apiService.deleteCompleted(id)
    }

    suspend fun updateTitle(id: Int, newTitle: String) {
        val updateTask = UpdateTask(
            id,
            title = newTitle
        )

        apiService.put(updateTask)
    }

    suspend fun updateDeadline(id: Int, newDeadline: LocalDateTime) {
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        val deadline = newDeadline.format(dateFormatter)

        val updateTask = UpdateTask(
            id,
            deadline = deadline
        )

        apiService.put(updateTask)
    }

    suspend fun updateDuration(id: Int, newDuration: Duration) {
        val updateTask = UpdateTask(
            id,
            duration = listOf(newDuration.inWholeSeconds.toInt(), 0)
        )

        apiService.put(updateTask)
    }

    suspend fun updatePriority(id: Int, newPriority: PriorityLevel) {
        val updateTask = UpdateTask(
            id,
            priority = newPriority
        )

        apiService.put(updateTask)
    }

    suspend fun addTask(newTask: NaiveNetworkTask) {
        apiService.post(newTask)
    }

    suspend fun setStatus(enabled: Boolean) {
        if (enabled) apiService.enable() else apiService.disable()
    }

    suspend fun getPriority(): PriorityAlgorithm {
        return apiService.getPriority()
    }

    suspend fun setPriority(priority: PriorityAlgorithm) {
        apiService.setPriority(priority)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Provides
    @Singleton
    fun provideTaskRepository(apiService: TaskApiService): TaskRepository {
        return TaskRepository(apiService)
    }
}