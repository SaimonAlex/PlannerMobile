package com.example.plannerapp.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plannerapp.data.models.LoginRequest
import com.example.plannerapp.data.models.RegisterRequest
import com.example.plannerapp.data.models.Result
import com.example.plannerapp.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val authRepository = AuthRepository()

    private val _loginResult = MutableLiveData<Result<com.example.plannerapp.data.models.AuthResponse>>()
    val loginResult: LiveData<Result<com.example.plannerapp.data.models.AuthResponse>> = _loginResult

    private val _registerResult = MutableLiveData<Result<com.example.plannerapp.data.models.AuthResponse>>()
    val registerResult: LiveData<Result<com.example.plannerapp.data.models.AuthResponse>> = _registerResult

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginResult.value = Result.Loading
            _loginResult.value = authRepository.login(LoginRequest(email, password))
        }
    }

    fun register(email: String, password: String, confirmPassword: String) {
        viewModelScope.launch {
            _registerResult.value = Result.Loading
            _registerResult.value = authRepository.register(RegisterRequest(email, password, confirmPassword))
        }
    }
}
