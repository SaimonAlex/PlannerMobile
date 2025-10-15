package com.example.plannerapp.data.models

data class User(
    val id: Int,
    val email: String,
    val role: String,
    val createdAt: String,
    val notesCount: Int = 0,
    val habitsCount: Int = 0
)

data class UserResponse(
    val id: Int,
    val email: String,
    val role: String,
    val createdAt: String,
    val notesCount: Int,
    val habitsCount: Int
) {
    fun toUser(): User = User(id, email, role, createdAt, notesCount, habitsCount)
}

data class UserStats(
    val userId: Int,
    val email: String,
    val notesCount: Int,
    val habitsCount: Int
)

data class AdminStats(
    val totalUsers: Int,
    val totalNotes: Int,
    val users: List<UserStats>
)