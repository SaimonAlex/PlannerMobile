package com.example.plannerapp.data.repository

import com.example.plannerapp.data.api.RetrofitInstance
import com.example.plannerapp.data.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class AdminRepository {
    private val apiService = RetrofitInstance.apiService

    suspend fun getUsers(): Result<List<User>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getUsers()
            if (response.isSuccessful) {
                response.body()?.let { userResponses ->

                    val users = userResponses.map { it.toUser() }
                    Result.Success(users)
                } ?: Result.Error(Exception("Empty response body"))
            } else {
                when (response.code()) {
                    401 -> Result.Error(Exception("Требуется авторизация"))
                    403 -> Result.Error(Exception("Недостаточно прав"))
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

    suspend fun updateUserRole(userId: Int, role: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateUserRole(userId, role)
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                when (response.code()) {
                    401 -> Result.Error(Exception("Требуется авторизация"))
                    403 -> Result.Error(Exception("Недостаточно прав"))
                    404 -> Result.Error(Exception("Пользователь не найден"))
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

    suspend fun deleteUser(userId: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deleteUser(userId)
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                when (response.code()) {
                    401 -> Result.Error(Exception("Требуется авторизация"))
                    403 -> Result.Error(Exception("Недостаточно прав"))
                    404 -> Result.Error(Exception("Пользователь не найден"))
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

    suspend fun getAllNotes(): Result<List<Note>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getNotes()
            if (response.isSuccessful) {
                response.body()?.let { notes ->
                    Result.Success(notes)
                } ?: Result.Error(Exception("Empty response body"))
            } else {
                when (response.code()) {
                    401 -> Result.Error(Exception("Требуется авторизация"))
                    403 -> Result.Error(Exception("Недостаточно прав"))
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

    suspend fun getStats(): Result<AdminStats> = withContext(Dispatchers.IO) {
        try {
            val usersResult = getUsers()
            val notesResult = getAllNotes()

            if (usersResult is Result.Success && notesResult is Result.Success) {
                val stats = AdminStats(
                    totalUsers = usersResult.data.size,
                    totalNotes = notesResult.data.size,
                    users = usersResult.data.map { user ->
                        UserStats(
                            userId = user.id,
                            email = user.email,
                            notesCount = user.notesCount,
                            habitsCount = user.habitsCount
                        )
                    }
                )
                Result.Success(stats)
            } else {
                Result.Error(Exception("Ошибка загрузки статистики"))
            }
        } catch (e: Exception) {
            Result.Error(Exception("Ошибка: ${e.message}"))
        }
    }
}