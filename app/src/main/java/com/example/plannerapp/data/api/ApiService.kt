package com.example.plannerapp.data.api

import com.example.plannerapp.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {


    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @GET("api/v1/auth/profile")
    suspend fun getProfile(): Response<AuthResponse>

    @GET("api/v1/notes")
    suspend fun getNotes(): Response<List<Note>>

    @GET("api/v1/notes/{id}")
    suspend fun getNote(@Path("id") id: Int): Response<Note>

    @POST("api/v1/notes")
    suspend fun createNote(@Body request: CreateNoteRequest): Response<Note>

    @PUT("api/v1/notes/{id}")
    suspend fun updateNote(@Path("id") id: Int, @Body request: UpdateNoteRequest): Response<Unit>

    @DELETE("api/v1/notes/{id}")
    suspend fun deleteNote(@Path("id") id: Int): Response<Unit>

    @GET("api/v1/habits")
    suspend fun getHabits(): Response<List<Habit>>

    @POST("api/v1/habits")
    suspend fun createHabit(@Body request: CreateHabitRequest): Response<Habit>

    @PUT("api/v1/habits/{id}")
    suspend fun updateHabit(@Path("id") id: Int, @Body request: CreateHabitRequest): Response<Unit>

    @PATCH("api/v1/habits/{id}/toggle")
    suspend fun toggleHabit(@Path("id") id: Int): Response<Unit>

    @DELETE("api/v1/habits/{id}")
    suspend fun deleteHabit(@Path("id") id: Int): Response<Unit>
    
    @GET("api/v1/users")
    suspend fun getUsers(): Response<List<UserResponse>>

    @PUT("api/v1/users/{id}/role")
    suspend fun updateUserRole(@Path("id") id: Int, @Body role: String): Response<Unit>

    @DELETE("api/v1/users/{id}")
    suspend fun deleteUser(@Path("id") id: Int): Response<Unit>
}