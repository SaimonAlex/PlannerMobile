package com.example.plannerapp.ui.habits

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.*
import com.example.plannerapp.R
import com.example.plannerapp.databinding.DialogHabitBinding
import com.example.plannerapp.data.models.CreateHabitRequest
import com.example.plannerapp.utils.showToast
import java.text.SimpleDateFormat
import java.util.*

class HabitDialog(
    private val context: Context,
    private val onSave: (CreateHabitRequest) -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogHabitBinding
    private val daysOfWeek = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DialogHabitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.setLayout(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )

        setupUI()
        setupClickListeners()
    }

    private fun setupUI() {
        val frequencies = arrayOf("Ежедневно", "Еженедельно", "Ежемесячно", "Ежегодно")
        val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, frequencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spFrequency.adapter = adapter

        setupDaysCheckboxes()

        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        binding.etStartDate.setText(currentDate)
    }

    private fun setupDaysCheckboxes() {
        for (i in 0 until 7) {
            val checkBox = CheckBox(context).apply {
                text = daysOfWeek[i]
                tag = (i + 1).toString()
            }
            binding.daysContainer.addView(checkBox)
        }
    }

    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            saveHabit()
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        binding.spFrequency.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                toggleDaysVisibility(position == 1)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun toggleDaysVisibility(show: Boolean) {
        binding.daysContainer.visibility = if (show) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun saveHabit() {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val frequency = binding.spFrequency.selectedItemPosition + 1
        val startDate = binding.etStartDate.text.toString().trim()
        val endDate = binding.etEndDate.text.toString().trim().takeIf { it.isNotEmpty() }

        if (title.isEmpty()) {
            context.showToast("Введите название привычки")
            return
        }

        if (startDate.isEmpty()) {
            context.showToast("Выберите дату начала")
            return
        }

        if (!isValidDate(startDate)) {
            context.showToast("Неверный формат даты начала. Используйте гггг-мм-дд")
            return
        }

        endDate?.let {
            if (!isValidDate(it)) {
                context.showToast("Неверный формат даты окончания. Используйте гггг-мм-дд")
                return
            }
        }

        val selectedDays = if (frequency == 2) {
            val days = mutableListOf<String>()
            for (i in 0 until binding.daysContainer.childCount) {
                val checkBox = binding.daysContainer.getChildAt(i) as? CheckBox
                if (checkBox?.isChecked == true) {
                    days.add(checkBox.tag.toString())
                }
            }
            if (days.isEmpty()) {
                context.showToast("Выберите дни недели")
                return
            }
            days.joinToString(",")
        } else {
            ""
        }

        val request = CreateHabitRequest(
            title = title,
            description = description,
            frequency = frequency,
            selectedDays = selectedDays,
            reminderTime = null,
            startDate = startDate,
            endDate = endDate
        )

        onSave(request)
        dismiss()
    }

    private fun isValidDate(dateString: String): Boolean {
        return try {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateString)
            true
        } catch (e: Exception) {
            false
        }
    }
}