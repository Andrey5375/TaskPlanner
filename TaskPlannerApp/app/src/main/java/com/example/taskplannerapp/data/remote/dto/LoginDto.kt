package com.example.taskplannerapp.data.remote.dto

data class LoginRequest(val idToken: String)

data class LoginResponse(val token: String, val uid: String)
