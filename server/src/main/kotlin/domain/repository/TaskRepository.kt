package com.taskplanner.domain.repository

import com.taskplanner.domain.model.Task

interface TaskRepository {
    suspend fun getTasksByUserId(userId: String): List<Task>
    suspend fun createTask(task: Task): Task
    suspend fun updateTask(id: Int, userId: String, task: Task): Task?
    suspend fun deleteTask(id: Int, userId: String): Boolean
}
