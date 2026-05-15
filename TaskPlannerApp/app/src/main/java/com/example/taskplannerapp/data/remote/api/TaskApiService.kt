package com.example.taskplannerapp.data.remote.api

import com.example.taskplannerapp.data.remote.dto.LoginRequest
import com.example.taskplannerapp.data.remote.dto.LoginResponse
import com.example.taskplannerapp.data.remote.dto.TaskDto
import retrofit2.Response
import retrofit2.http.*

interface TaskApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("tasks")
    suspend fun getTasks(): Response<List<TaskDto>>

    @POST("tasks")
    suspend fun createTask(@Body task: TaskDto): Response<TaskDto>

    @PUT("tasks/{id}")
    suspend fun updateTask(@Path("id") id: Int, @Body task: TaskDto): Response<TaskDto>

    @DELETE("tasks/{id}")
    suspend fun deleteTask(@Path("id") id: Int): Response<Unit>
}
