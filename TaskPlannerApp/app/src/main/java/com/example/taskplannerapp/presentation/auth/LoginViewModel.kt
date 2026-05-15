package com.example.taskplannerapp.presentation.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskplannerapp.data.local.TokenStorage
import com.example.taskplannerapp.data.remote.dto.LoginRequest
import com.example.taskplannerapp.di.AppModule
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class LoginUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isLoggedIn: Boolean = false
)

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val auth = FirebaseAuth.getInstance()

    fun login(email: String, password: String, context: Context) {
        viewModelScope.launch {
            _uiState.value = LoginUiState(isLoading = true)
            runCatching {
                val firebaseResult = auth.signInWithEmailAndPassword(email, password).await()
                val idToken = firebaseResult.user?.getIdToken(false)?.await()?.token
                    ?: throw Exception("Не удалось получить Firebase токен")

                val response = AppModule.taskApiService.login(LoginRequest(idToken))
                if (response.isSuccessful) {
                    val body = response.body()!!
                    TokenStorage.saveToken(context, body.token)
                } else {
                    throw Exception("Ошибка сервера: ${response.code()}")
                }
            }.fold(
                onSuccess = { _uiState.value = LoginUiState(isLoggedIn = true) },
                onFailure = { _uiState.value = LoginUiState(error = it.message) }
            )
        }
    }

    fun register(email: String, password: String, context: Context) {
        viewModelScope.launch {
            _uiState.value = LoginUiState(isLoading = true)
            runCatching {
                val firebaseResult = auth.createUserWithEmailAndPassword(email, password).await()
                val idToken = firebaseResult.user?.getIdToken(false)?.await()?.token
                    ?: throw Exception("Не удалось получить Firebase токен")

                val response = AppModule.taskApiService.login(LoginRequest(idToken))
                if (response.isSuccessful) {
                    TokenStorage.saveToken(context, response.body()!!.token)
                } else {
                    throw Exception("Ошибка сервера: ${response.code()}")
                }
            }.fold(
                onSuccess = { _uiState.value = LoginUiState(isLoggedIn = true) },
                onFailure = { _uiState.value = LoginUiState(error = it.message) }
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
