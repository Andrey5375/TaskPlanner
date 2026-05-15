package com.taskplanner.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: Int = 0,
    val userId: String = "",
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val createdAt: String = "",
    val dueDate: String? = null
)
