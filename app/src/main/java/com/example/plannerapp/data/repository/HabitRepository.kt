package com.example.plannerapp.data.repository

import com.example.plannerapp.data.api.RetrofitInstance
import com.example.plannerapp.data.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class HabitRepository {
    private val apiService = RetrofitInstance.apiService

    suspend fun getHabits(): Result<List<Habit>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getHabits()
            if (response.isSuccessful) {
                response.body()?.let { habits ->
                    Result.Success(habits)
                } ?: Result.Error(Exception("Empty response body"))
            } else {
                when (response.code()) {
                    401 -> Result.Error(Exception("Требуется авторизация"))
                    else -> Result.Error(Exception("Ошибка сервера: ${response.code()}"))
                }
            }
        } catch (e: IOException) {
            Result.Error(Exception("Ошибка сети: ${e.message}"))
        } catch (e: HttpException) {
            Result.Error(Exception("HTTP ошибка: ${e.code()}"))
        } catch (e: Exception) {
            Result.Error(Exception("Неизвестная ошибка: ${e.message}"))
        }
    }

    suspend fun createHabit(habit: CreateHabitRequest): Result<Habit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createHabit(habit)
            if (response.isSuccessful) {
                response.body()?.let { createdHabit ->
                    Result.Success(createdHabit)
                } ?: Result.Error(Exception("Empty response body"))
            } else {
                when (response.code()) {
                    400 -> Result.Error(Exception("Некорректные данные"))
                    401 -> Result.Error(Exception("Требуется авторизация"))
                    else -> Result.Error(Exception("Ошибка сервера: ${response.code()}"))
                }
            }
        } catch (e: IOException) {
            Result.Error(Exception("Ошибка сети: ${e.message}"))
        } catch (e: HttpException) {
            Result.Error(Exception("HTTP ошибка: ${e.code()}"))
        } catch (e: Exception) {
            Result.Error(Exception("Неизвестная ошибка: ${e.message}"))
        }
    }

    suspend fun updateHabit(id: Int, habit: CreateHabitRequest): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateHabit(id, habit)
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                when (response.code()) {
                    401 -> Result.Error(Exception("Требуется авторизация"))
                    404 -> Result.Error(Exception("Привычка не найдена"))
                    else -> Result.Error(Exception("Ошибка сервера: ${response.code()}"))
                }
            }
        } catch (e: IOException) {
            Result.Error(Exception("Ошибка сети: ${e.message}"))
        } catch (e: HttpException) {
            Result.Error(Exception("HTTP ошибка: ${e.code()}"))
        } catch (e: Exception) {
            Result.Error(Exception("Неизвестная ошибка: ${e.message}"))
        }
    }

    suspend fun toggleHabit(id: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.toggleHabit(id)
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                when (response.code()) {
                    401 -> Result.Error(Exception("Требуется авторизация"))
                    404 -> Result.Error(Exception("Привычка не найдена"))
                    else -> Result.Error(Exception("Ошибка сервера: ${response.code()}"))
                }
            }
        } catch (e: IOException) {
            Result.Error(Exception("Ошибка сети: ${e.message}"))
        } catch (e: HttpException) {
            Result.Error(Exception("HTTP ошибка: ${e.code()}"))
        } catch (e: Exception) {
            Result.Error(Exception("Неизвестная ошибка: ${e.message}"))
        }
    }

    suspend fun deleteHabit(id: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deleteHabit(id)
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                when (response.code()) {
                    401 -> Result.Error(Exception("Требуется авторизация"))
                    404 -> Result.Error(Exception("Привычка не найдена"))
                    else -> Result.Error(Exception("Ошибка сервера: ${response.code()}"))
                }
            }
        } catch (e: IOException) {
            Result.Error(Exception("Ошибка сети: ${e.message}"))
        } catch (e: HttpException) {
            Result.Error(Exception("HTTP ошибка: ${e.code()}"))
        } catch (e: Exception) {
            Result.Error(Exception("Неизвестная ошибка: ${e.message}"))
        }
    }
}