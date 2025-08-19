package com.example.taskscheduler

import kotlin.time.Duration
import java.time.LocalDateTime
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

@Singleton
class TaskRepository @Inject constructor(
    private val apiService: TaskApiService
) {
    private fun NetworkTask.toTask(): Task {
        val parsedDeadline = LocalDateTime.parse(deadline)
        val parsedDuration = duration.first().toDuration(DurationUnit.SECONDS)

        return Task(id, title, parsedDeadline, parsedDuration, priority)
    }

    suspend fun getTasks(): List<Task> {
        val tasks = apiService.get().tasks

        return tasks.map { it.toTask() }
    }

    suspend fun getCompleted(): List<Task> {
        val tasks = apiService.get().completed

        return tasks.map { it.toTask() }
    }
}