package com.example.plannerapp.ui.habits

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plannerapp.data.models.CreateHabitRequest
import com.example.plannerapp.data.models.Result
import com.example.plannerapp.data.repository.HabitRepository
import kotlinx.coroutines.launch

class HabitsViewModel : ViewModel() {
    private val habitRepository = HabitRepository()

    private val _habitsResult = MutableLiveData<Result<List<com.example.plannerapp.data.models.Habit>>>()
    val habitsResult: LiveData<Result<List<com.example.plannerapp.data.models.Habit>>> = _habitsResult

    private val _toggleResult = MutableLiveData<Result<Unit>>()
    val toggleResult: LiveData<Result<Unit>> = _toggleResult

    private val _deleteResult = MutableLiveData<Result<Unit>>()
    val deleteResult: LiveData<Result<Unit>> = _deleteResult

    private val _createResult = MutableLiveData<Result<com.example.plannerapp.data.models.Habit>>()
    val createResult: LiveData<Result<com.example.plannerapp.data.models.Habit>> = _createResult

    fun loadHabits() {
        viewModelScope.launch {
            _habitsResult.value = Result.Loading
            _habitsResult.value = habitRepository.getHabits()
        }
    }

    fun toggleHabit(habitId: Int) {
        viewModelScope.launch {
            _toggleResult.value = Result.Loading
            _toggleResult.value = habitRepository.toggleHabit(habitId)
        }
    }

    fun deleteHabit(habitId: Int) {
        viewModelScope.launch {
            _deleteResult.value = Result.Loading
            _deleteResult.value = habitRepository.deleteHabit(habitId)
        }
    }

    fun createHabit(request: CreateHabitRequest) {
        viewModelScope.launch {
            _createResult.value = Result.Loading
            _createResult.value = habitRepository.createHabit(request)
        }
    }
}