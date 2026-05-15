package com.example.taskplannerapp.domain.repository

import com.example.taskplannerapp.domain.model.Task

interface TaskRepository {
    suspend fun getTasks(): Result<List<Task>>
    suspend fun createTask(task: Task): Result<Task>
    suspend fun updateTask(task: Task): Result<Task>
    suspend fun deleteTask(id: Int): Result<Unit>
}
