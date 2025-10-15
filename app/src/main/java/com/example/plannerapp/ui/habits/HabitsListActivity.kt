package com.example.plannerapp.ui.habits

import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.plannerapp.databinding.ActivityHabitsListBinding
import com.example.plannerapp.ui.BaseActivity
import com.example.plannerapp.utils.showToast

class HabitsListActivity : BaseActivity() {
    private lateinit var binding: ActivityHabitsListBinding
    private val viewModel: HabitsViewModel by viewModels()
    private lateinit var habitsAdapter: HabitsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHabitsListBinding.inflate(layoutInflater)
        baseBinding.contentContainer.removeAllViews()
        baseBinding.contentContainer.addView(binding.root)

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
        loadHabits()
    }

    private fun setupRecyclerView() {
        habitsAdapter = HabitsAdapter(emptyList()) { habit, action ->
            when (action) {
                "toggle" -> toggleHabit(habit.id)
                "delete" -> deleteHabit(habit.id)
            }
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@HabitsListActivity)
            adapter = habitsAdapter
        }
    }

    private fun setupClickListeners() {
        binding.fab.setOnClickListener {
            showCreateHabitDialog()
        }

        binding.swipeRefresh.setOnRefreshListener {
            loadHabits()
        }
    }

    private fun observeViewModel() {
        viewModel.habitsResult.observe(this) { result ->
            binding.swipeRefresh.isRefreshing = false
            binding.progressBar.visibility = android.view.View.GONE

            when (result) {
                is com.example.plannerapp.data.models.Result.Success -> {
                    habitsAdapter.updateList(result.data)
                    if (result.data.isEmpty()) {
                        binding.tvEmpty.visibility = android.view.View.VISIBLE
                    } else {
                        binding.tvEmpty.visibility = android.view.View.GONE
                    }
                }
                is com.example.plannerapp.data.models.Result.Error -> {
                    showToast("Ошибка загрузки: ${result.exception.message}")
                }
                else -> {}
            }
        }

        viewModel.toggleResult.observe(this) { result ->
            when (result) {
                is com.example.plannerapp.data.models.Result.Success -> {
                    showToast("Статус привычки изменен")
                    loadHabits()
                }
                is com.example.plannerapp.data.models.Result.Error -> {
                    showToast("Ошибка: ${result.exception.message}")
                }
                else -> {}
            }
        }

        viewModel.deleteResult.observe(this) { result ->
            when (result) {
                is com.example.plannerapp.data.models.Result.Success -> {
                    showToast("Привычка удалена")
                    loadHabits()
                }
                is com.example.plannerapp.data.models.Result.Error -> {
                    showToast("Ошибка удаления: ${result.exception.message}")
                }
                else -> {}
            }
        }
    }

    private fun loadHabits() {
        binding.progressBar.visibility = android.view.View.VISIBLE
        viewModel.loadHabits()
    }

    private fun toggleHabit(habitId: Int) {
        viewModel.toggleHabit(habitId)
    }

    private fun deleteHabit(habitId: Int) {
        viewModel.deleteHabit(habitId)
    }

    private fun showCreateHabitDialog() {
        val dialog = HabitDialog(this) { habitRequest ->
            createHabit(habitRequest)
        }
        dialog.show()
    }

    private fun createHabit(request: com.example.plannerapp.data.models.CreateHabitRequest) {
        viewModel.createHabit(request)
    }
}