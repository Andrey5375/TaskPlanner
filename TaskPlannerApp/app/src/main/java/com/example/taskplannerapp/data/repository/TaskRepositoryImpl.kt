package com.example.taskplannerapp.data.repository

import com.example.taskplannerapp.data.remote.api.TaskApiService
import com.example.taskplannerapp.data.remote.dto.toDomain
import com.example.taskplannerapp.data.remote.dto.toDto
import com.example.taskplannerapp.domain.model.Task
import com.example.taskplannerapp.domain.repository.TaskRepository

class TaskRepositoryImpl(private val api: TaskApiService) : TaskRepository {

    override suspend fun getTasks(): Result<List<Task>> = runCatching {
        val response = api.getTasks()
        if (response.isSuccessful) {
            response.body()!!.map { it.toDomain() }
        } else {
            throw Exception("Error ${response.code()}: ${response.message()}")
        }
    }

    override suspend fun createTask(task: Task): Result<Task> = runCatching {
        val response = api.createTask(task.toDto())
        if (response.isSuccessful) {
            response.body()!!.toDomain()
        } else {
            throw Exception("Error ${response.code()}: ${response.message()}")
        }
    }

    override suspend fun updateTask(task: Task): Result<Task> = runCatching {
        val response = api.updateTask(task.id, task.toDto())
        if (response.isSuccessful) {
            response.body()!!.toDomain()
        } else {
            throw Exception("Error ${response.code()}: ${response.message()}")
        }
    }

    override suspend fun deleteTask(id: Int): Result<Unit> = runCatching {
        val response = api.deleteTask(id)
        if (!response.isSuccessful) {
            throw Exception("Error ${response.code()}: ${response.message()}")
        }
    }
}
