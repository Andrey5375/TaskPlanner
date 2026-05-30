package com.example.taskplannerapp.presentation.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskplannerapp.data.local.TokenStorage
import com.example.taskplannerapp.data.remote.dto.LoginRequest
import com.example.taskplannerapp.di.AppModule
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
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
                    ?: throw Exception("Не удалось получить токен")

                val response = AppModule.taskApiService.login(LoginRequest(idToken))
                if (response.isSuccessful) {
                    TokenStorage.saveToken(context, response.body()!!.token)
                } else {
                    throw Exception("Ошибка сервера: ${response.code()}")
                }
            }.fold(
                onSuccess = { _uiState.value = LoginUiState(isLoggedIn = true) },
                onFailure = { _uiState.value = LoginUiState(error = mapFirebaseError(it)) }
            )
        }
    }

    fun register(email: String, password: String, context: Context) {
        viewModelScope.launch {
            _uiState.value = LoginUiState(isLoading = true)
            runCatching {
                val firebaseResult = auth.createUserWithEmailAndPassword(email, password).await()
                val idToken = firebaseResult.user?.getIdToken(false)?.await()?.token
                    ?: throw Exception("Не удалось получить токен")

                val response = AppModule.taskApiService.login(LoginRequest(idToken))
                if (response.isSuccessful) {
                    TokenStorage.saveToken(context, response.body()!!.token)
                } else {
                    throw Exception("Ошибка сервера: ${response.code()}")
                }
            }.fold(
                onSuccess = { _uiState.value = LoginUiState(isLoggedIn = true) },
                onFailure = { _uiState.value = LoginUiState(error = mapFirebaseError(it)) }
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun mapFirebaseError(e: Throwable): String = when (e) {
        is FirebaseAuthInvalidCredentialsException -> "Неверный email или пароль"
        is FirebaseAuthInvalidUserException -> "Пользователь с таким email не найден"
        is FirebaseAuthWeakPasswordException -> "Слабый пароль — минимум 6 символов"
        is FirebaseAuthUserCollisionException -> "Этот email уже зарегистрирован"
        else -> e.message?.let { msg ->
            when {
                msg.contains("INVALID_LOGIN_CREDENTIALS") -> "Неверный email или пароль"
                msg.contains("EMAIL_NOT_FOUND") -> "Пользователь с таким email не найден"
                msg.contains("WRONG_PASSWORD") -> "Неверный пароль"
                msg.contains("TOO_MANY_REQUESTS") -> "Слишком много попыток. Попробуй позже"
                msg.contains("NETWORK_ERROR") || msg.contains("Unable to resolve host") ->
                    "Нет подключения к интернету"
                msg.contains("сервера") -> msg
                else -> "Ошибка: $msg"
            }
        } ?: "Неизвестная ошибка"
    }
}
