package com.example.taskplannerapp.data.remote.dto

import com.example.taskplannerapp.domain.model.Task
import com.google.gson.annotations.SerializedName

data class TaskDto(
    val id: Int = 0,
    @SerializedName("userId") val userId: String = "",
    val title: String,
    val description: String = "",
    @SerializedName("isCompleted") val isCompleted: Boolean = false,
    @SerializedName("createdAt") val createdAt: String = "",
    @SerializedName("dueDate") val dueDate: String? = null
)

fun TaskDto.toDomain() = Task(
    id = id,
    userId = userId,
    title = title,
    description = description,
    isCompleted = isCompleted,
    createdAt = createdAt,
    dueDate = dueDate
)

fun Task.toDto() = TaskDto(
    id = id,
    userId = userId,
    title = title,
    description = description,
    isCompleted = isCompleted,
    createdAt = createdAt,
    dueDate = dueDate
)
