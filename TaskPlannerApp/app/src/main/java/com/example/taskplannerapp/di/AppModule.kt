package com.example.taskplannerapp.di

import android.content.Context
import com.example.taskplannerapp.data.local.TokenStorage
import com.example.taskplannerapp.data.remote.AuthInterceptor
import com.example.taskplannerapp.data.remote.api.TaskApiService
import com.example.taskplannerapp.data.repository.TaskRepositoryImpl
import com.example.taskplannerapp.domain.repository.TaskRepository
import com.example.taskplannerapp.domain.usecase.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AppModule {

    // Для эмулятора Android используй 10.0.2.2, для реального устройства — IP компьютера
    private const val BASE_URL = "http://10.0.2.2:8080/"

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val retrofit: Retrofit by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor { TokenStorage.getToken(appContext) })
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val taskApiService: TaskApiService by lazy {
        retrofit.create(TaskApiService::class.java)
    }

    fun provideTaskRepository(): TaskRepository = TaskRepositoryImpl(taskApiService)

    fun provideGetTasksUseCase() = GetTasksUseCase(provideTaskRepository())
    fun provideCreateTaskUseCase() = CreateTaskUseCase(provideTaskRepository())
    fun provideUpdateTaskUseCase() = UpdateTaskUseCase(provideTaskRepository())
    fun provideDeleteTaskUseCase() = DeleteTaskUseCase(provideTaskRepository())
}
