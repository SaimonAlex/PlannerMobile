package com.example.plannerapp.ui.admin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plannerapp.data.models.Result
import com.example.plannerapp.data.repository.AdminRepository
import kotlinx.coroutines.launch

class AdminViewModel : ViewModel() {
    private val adminRepository = AdminRepository()

    private val _usersResult = MutableLiveData<Result<List<com.example.plannerapp.data.models.User>>>()
    val usersResult: LiveData<Result<List<com.example.plannerapp.data.models.User>>> = _usersResult

    private val _notesResult = MutableLiveData<Result<List<com.example.plannerapp.data.models.Note>>>()
    val notesResult: LiveData<Result<List<com.example.plannerapp.data.models.Note>>> = _notesResult

    private val _statsResult = MutableLiveData<Result<com.example.plannerapp.data.models.AdminStats>>()
    val statsResult: LiveData<Result<com.example.plannerapp.data.models.AdminStats>> = _statsResult

    private val _updateRoleResult = MutableLiveData<Result<Unit>>()
    val updateRoleResult: LiveData<Result<Unit>> = _updateRoleResult

    private val _deleteUserResult = MutableLiveData<Result<Unit>>()
    val deleteUserResult: LiveData<Result<Unit>> = _deleteUserResult

    fun loadUsers() {
        viewModelScope.launch {
            _usersResult.value = Result.Loading
            _usersResult.value = adminRepository.getUsers()
        }
    }

    fun loadAllNotes() {
        viewModelScope.launch {
            _notesResult.value = Result.Loading
            _notesResult.value = adminRepository.getAllNotes()
        }
    }

    fun loadStats() {
        viewModelScope.launch {
            _statsResult.value = Result.Loading
            _statsResult.value = adminRepository.getStats()
        }
    }

    fun updateUserRole(userId: Int, role: String) {
        viewModelScope.launch {
            _updateRoleResult.value = Result.Loading
            _updateRoleResult.value = adminRepository.updateUserRole(userId, role)
        }
    }

    fun deleteUser(userId: Int) {
        viewModelScope.launch {
            _deleteUserResult.value = Result.Loading
            _deleteUserResult.value = adminRepository.deleteUser(userId)
        }
    }
}