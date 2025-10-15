package com.example.plannerapp.data.repository

import com.example.plannerapp.data.api.RetrofitInstance
import com.example.plannerapp.data.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class NoteRepository {
    private val apiService = RetrofitInstance.apiService

    suspend fun getNotes(): Result<List<Note>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getNotes()
            if (response.isSuccessful) {
                response.body()?.let { notes ->
                    Result.Success(notes)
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

    suspend fun getNote(id: Int): Result<Note> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getNote(id)
            if (response.isSuccessful) {
                response.body()?.let { note ->
                    Result.Success(note)
                } ?: Result.Error(Exception("Empty response body"))
            } else {
                when (response.code()) {
                    401 -> Result.Error(Exception("Требуется авторизация"))
                    404 -> Result.Error(Exception("Заметка не найдена"))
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

    suspend fun createNote(note: CreateNoteRequest): Result<Note> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createNote(note)
            if (response.isSuccessful) {
                response.body()?.let { createdNote ->
                    Result.Success(createdNote)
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

    suspend fun updateNote(id: Int, note: UpdateNoteRequest): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateNote(id, note)
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                when (response.code()) {
                    401 -> Result.Error(Exception("Требуется авторизация"))
                    404 -> Result.Error(Exception("Заметка не найдена"))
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

    suspend fun deleteNote(id: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deleteNote(id)
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                when (response.code()) {
                    401 -> Result.Error(Exception("Требуется авторизация"))
                    404 -> Result.Error(Exception("Заметка не найдена"))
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