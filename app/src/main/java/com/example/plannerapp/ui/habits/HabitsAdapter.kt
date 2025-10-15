package com.example.plannerapp.ui.habits

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.switchmaterial.SwitchMaterial
import com.example.plannerapp.R

class HabitsAdapter(
    private var habits: List<com.example.plannerapp.data.models.Habit>,
    private val onHabitAction: (com.example.plannerapp.data.models.Habit, String) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        private val tvFrequency: TextView = itemView.findViewById(R.id.tvFrequency)
        private val tvStartDate: TextView = itemView.findViewById(R.id.tvStartDate)
        private val switchActive: SwitchMaterial = itemView.findViewById(R.id.switchActive)
        private val btnDelete: View = itemView.findViewById(R.id.btnDelete)
        private val cardView: MaterialCardView = itemView.findViewById(R.id.cardView)

        fun bind(habit: com.example.plannerapp.data.models.Habit) {
            tvTitle.text = habit.title
            tvDescription.text = habit.description.ifEmpty { "Нет описания" }
            tvFrequency.text = getFrequencyDisplay(habit)
            tvStartDate.text = "Начало: ${formatDate(habit.startDate)}"

            switchActive.isChecked = habit.isActive
            switchActive.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked != habit.isActive) {
                    onHabitAction(habit, "toggle")
                }
            }

            btnDelete.setOnClickListener {
                onHabitAction(habit, "delete")
            }

            cardView.setOnClickListener {
            }
        }

        private fun getFrequencyDisplay(habit: com.example.plannerapp.data.models.Habit): String {
            return when (habit.frequency) {
                1 -> "Ежедневно"
                2 -> "Еженедельно: ${habit.selectedDays}"
                3 -> "Ежемесячно"
                4 -> "Ежегодно"
                else -> "Ежедневно"
            }
        }

        private fun formatDate(dateString: String): String {
            return try {
                val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                val outputFormat = java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault())
                val date = inputFormat.parse(dateString)
                outputFormat.format(date!!)
            } catch (e: Exception) {
                dateString
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(habits[position])
    }

    override fun getItemCount(): Int = habits.size

    fun updateList(newHabits: List<com.example.plannerapp.data.models.Habit>) {
        habits = newHabits
        notifyDataSetChanged()
    }
}