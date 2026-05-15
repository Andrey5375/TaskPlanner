package com.example.taskplannerapp.domain.usecase

import com.example.taskplannerapp.domain.model.Task
import com.example.taskplannerapp.domain.repository.TaskRepository

class GetTasksUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(): Result<List<Task>> = repository.getTasks()
}
