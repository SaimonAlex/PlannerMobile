package com.example.plannerapp.data.models

data class AuthResponse(
    val id: Int,
    val email: String,
    val role: String,
    val token: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    val confirmPassword: String
)