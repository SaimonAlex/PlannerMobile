package com.example.plannerapp.data.models

import java.text.SimpleDateFormat
import java.util.*

data class Habit(
    val id: Int,
    val title: String,
    val description: String,
    val frequency: Int,
    val selectedDays: String,
    val reminderTime: String?,
    val startDate: String,
    val endDate: String?,
    val isActive: Boolean,
    val creatorEmail: String,
    val createdAt: String,
    val updatedAt: String?
) {

    val startDateAsDate: Date?
        get() = parseDate(startDate)

    val endDateAsDate: Date?
        get() = endDate?.let { parseDate(it) }

    private fun parseDate(dateString: String): Date? {
        return try {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateString)
        } catch (e: Exception) {
            null
        }
    }
}

data class CreateHabitRequest(
    val title: String,
    val description: String,
    val frequency: Int,
    val selectedDays: String,
    val reminderTime: String?,
    val startDate: String,
    val endDate: String?
)