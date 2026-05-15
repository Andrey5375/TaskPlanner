package com.example.taskplannerapp.domain.model

data class Task(
    val id: Int = 0,
    val userId: String = "",
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val createdAt: String = "",
    val dueDate: String? = null
)
