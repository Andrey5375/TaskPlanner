package com.example.taskplannerapp.domain.usecase

import com.example.taskplannerapp.domain.model.Task
import com.example.taskplannerapp.domain.repository.TaskRepository

class CreateTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(task: Task): Result<Task> = repository.createTask(task)
}
