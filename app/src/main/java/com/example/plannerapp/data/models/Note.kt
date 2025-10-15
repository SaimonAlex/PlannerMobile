package com.example.plannerapp.data.models

import java.text.SimpleDateFormat
import java.util.*

data class Note(
    val id: Int,
    val title: String,
    val content: String,
    val noteDate: String,
    val importance: Int,
    val creatorEmail: String,
    val createdAt: String,
    val updatedAt: String?,
    val attachments: List<Attachment> = emptyList()
) {
    val importanceText: String
        get() = when (importance) {
            1 -> "Обычная"
            2 -> "Важная"
            3 -> "Срочная"
            else -> "Обычная"
        }

    val formattedDate: String
        get() = try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            val date = inputFormat.parse(noteDate)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            noteDate
        }

    val noteDateAsDate: Date?
        get() = try {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(noteDate)
        } catch (e: Exception) {
            null
        }
}

data class Attachment(
    val id: Int,
    val fileName: String,
    val contentType: String,
    val fileSize: Long,
    val fileSizeFormatted: String,
    val uploadedAt: String
)

data class CreateNoteRequest(
    val title: String,
    val content: String,
    val noteDate: String,
    val importance: Int
)

data class UpdateNoteRequest(
    val id: Int,
    val title: String,
    val content: String,
    val noteDate: String,
    val importance: Int
)