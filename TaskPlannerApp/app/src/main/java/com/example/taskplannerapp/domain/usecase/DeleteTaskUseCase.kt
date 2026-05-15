package com.example.taskplannerapp.domain.usecase

import com.example.taskplannerapp.domain.repository.TaskRepository

class DeleteTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(id: Int): Result<Unit> = repository.deleteTask(id)
}
