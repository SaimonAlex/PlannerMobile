package com.example.plannerapp.data.repository

import com.example.plannerapp.data.api.RetrofitInstance
import com.example.plannerapp.data.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import android.util.Log

class AuthRepository {
    private val apiService = RetrofitInstance.apiService
    private val TAG = "AuthRepository"

    suspend fun login(request: LoginRequest): Result<AuthResponse> = withContext(Dispatchers.IO) {
        return@withContext try {
            Log.d(TAG, "Attempting login for: ${request.email}")
            val response = apiService.login(request)

            if (response.isSuccessful) {
                response.body()?.let { authResponse ->
                    Log.d(TAG, "Login successful for: ${request.email}")
                    Result.Success(authResponse)
                } ?: run {
                    Log.e(TAG, "Empty response body")
                    Result.Error(Exception("Пустой ответ от сервера"))
                }
            } else {
                Log.e(TAG, "Login failed: ${response.code()} - ${response.message()}")
                when (response.code()) {
                    401 -> Result.Error(Exception("Неверный email или пароль"))
                    400 -> Result.Error(Exception("Некорректные данные"))
                    else -> Result.Error(Exception("Ошибка сервера: ${response.code()}"))
                }
            }
        } catch (e: IOException) {
            Log.e(TAG, "Network error during login", e)
            Result.Error(Exception("Ошибка сети: ${e.message}"))
        } catch (e: HttpException) {
            Log.e(TAG, "HTTP error during login: ${e.code()}")
            Result.Error(Exception("Ошибка сервера: ${e.code()}"))
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error during login", e)
            Result.Error(Exception("Неизвестная ошибка: ${e.message}"))
        }
    }

    suspend fun register(request: RegisterRequest): Result<AuthResponse> = withContext(Dispatchers.IO) {
        return@withContext try {
            Log.d(TAG, "Attempting registration for: ${request.email}")
            val response = apiService.register(request)


            if (response.isSuccessful) {
                response.body()?.let { authResponse ->
                    Log.d(TAG, "Registration successful for: ${request.email}")
                    Result.Success(authResponse)
                } ?: run {
                    Log.e(TAG, "Empty response body")
                    Result.Error(Exception("Пустой ответ от сервера"))
                }
            } else {
                Log.e(TAG, "Registration failed: ${response.code()} - ${response.message()}")
                when (response.code()) {
                    400 -> Result.Error(Exception("Пользователь уже существует или некорректные данные"))
                    else -> Result.Error(Exception("Ошибка сервера: ${response.code()}"))
                }
            }
        } catch (e: IOException) {
            Log.e(TAG, "Network error during registration", e)
            Result.Error(Exception("Ошибка сети: ${e.message}"))
        } catch (e: HttpException) {
            Log.e(TAG, "HTTP error during registration: ${e.code()}")
            Result.Error(Exception("Ошибка сервера: ${e.code()}"))
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error during registration", e)
            Result.Error(Exception("Неизвестная ошибка: ${e.message}"))
        }
    }

    suspend fun getProfile(): Result<AuthResponse> = withContext(Dispatchers.IO) {
        return@withContext try {
            Log.d(TAG, "Getting user profile")
            val response = apiService.getProfile()

            if (response.isSuccessful) {
                response.body()?.let { authResponse ->
                    Log.d(TAG, "Profile retrieved successfully")
                    Result.Success(authResponse)
                } ?: run {
                    Log.e(TAG, "Empty profile response")
                    Result.Error(Exception("Пустой ответ профиля"))
                }
            } else {
                Log.e(TAG, "Profile retrieval failed: ${response.code()}")
                when (response.code()) {
                    401 -> Result.Error(Exception("Требуется авторизация"))
                    else -> Result.Error(Exception("Ошибка сервера: ${response.code()}"))
                }
            }
        } catch (e: IOException) {
            Log.e(TAG, "Network error during profile retrieval", e)
            Result.Error(Exception("Ошибка сети: ${e.message}"))
        } catch (e: HttpException) {
            Log.e(TAG, "HTTP error during profile retrieval: ${e.code()}")
            Result.Error(Exception("Ошибка сервера: ${e.code()}"))
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error during profile retrieval", e)
            Result.Error(Exception("Неизвестная ошибка: ${e.message}"))
        }
    }
}