package com.example.plannerapp.ui.notes

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plannerapp.data.models.Result
import com.example.plannerapp.data.models.CreateNoteRequest
import com.example.plannerapp.data.models.UpdateNoteRequest
import com.example.plannerapp.data.repository.NoteRepository
import kotlinx.coroutines.launch

class NotesViewModel : ViewModel() {
    private val noteRepository = NoteRepository()

    private val _notesResult = MutableLiveData<Result<List<com.example.plannerapp.data.models.Note>>>()
    val notesResult: LiveData<Result<List<com.example.plannerapp.data.models.Note>>> = _notesResult

    private val _createResult = MutableLiveData<Result<com.example.plannerapp.data.models.Note>>()
    val createResult: LiveData<Result<com.example.plannerapp.data.models.Note>> = _createResult

    private val _updateResult = MutableLiveData<Result<Unit>>()
    val updateResult: LiveData<Result<Unit>> = _updateResult

    private val _deleteResult = MutableLiveData<Result<Unit>>()
    val deleteResult: LiveData<Result<Unit>> = _deleteResult
    private val _noteResult = MutableLiveData<Result<com.example.plannerapp.data.models.Note>>()
    val noteResult: LiveData<Result<com.example.plannerapp.data.models.Note>> = _noteResult

    fun loadNotes() {
        viewModelScope.launch {
            _notesResult.value = Result.Loading
            _notesResult.value = noteRepository.getNotes()
        }
    }

    fun loadNote(id: Int) {
        viewModelScope.launch {
            _noteResult.value = Result.Loading
            _noteResult.value = noteRepository.getNote(id)
        }
    }

    fun createNote(request: CreateNoteRequest) {
        viewModelScope.launch {
            _createResult.value = Result.Loading
            _createResult.value = noteRepository.createNote(request)
        }
    }

    fun updateNote(request: UpdateNoteRequest) {
        viewModelScope.launch {
            _updateResult.value = Result.Loading
            _updateResult.value = noteRepository.updateNote(request.id, request)
        }
    }

    fun deleteNote(noteId: Int) {
        viewModelScope.launch {
            _deleteResult.value = Result.Loading
            _deleteResult.value = noteRepository.deleteNote(noteId)
        }
    }
}