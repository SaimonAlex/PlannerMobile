package com.example.plannerapp.ui.calendar

import android.os.Bundle
import androidx.activity.viewModels
import com.example.plannerapp.databinding.ActivityCalendarBinding
import com.example.plannerapp.ui.BaseActivity
import com.example.plannerapp.utils.showToast
import java.text.SimpleDateFormat
import java.util.*

class CalendarActivity : BaseActivity() {
    private lateinit var binding: ActivityCalendarBinding
    private val viewModel: CalendarViewModel by viewModels()
    private var currentDate = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCalendarBinding.inflate(layoutInflater)
        baseBinding.contentContainer.removeAllViews()
        baseBinding.contentContainer.addView(binding.root)
        setupCalendar()
        observeViewModel()
        loadData()
    }

    private fun setupCalendar() {
        val today = Calendar.getInstance()

        binding.datePicker.init(
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH),
            today.get(Calendar.DAY_OF_MONTH)
        ) { _, year, month, day ->
            currentDate.set(year, month, day)
            updateDayEvents()
        }

        setupPeriodButtons()
    }

    private fun setupPeriodButtons() {
        binding.btnDay.setOnClickListener { filterByPeriod("day") }
        binding.btnWeek.setOnClickListener { filterByPeriod("week") }
        binding.btnMonth.setOnClickListener { filterByPeriod("month") }
        binding.btnYear.setOnClickListener { filterByPeriod("year") }
    }

    private fun observeViewModel() {
        viewModel.calendarData.observe(this) { result ->
            binding.progressBar.visibility = android.view.View.GONE

            when (result) {
                is com.example.plannerapp.data.models.Result.Success -> {
                    updateCalendarView(result.data.notes, result.data.habits)
                    updateDayEvents()
                }
                is com.example.plannerapp.data.models.Result.Error -> {
                    showToast("Ошибка загрузки: ${result.exception.message}")
                }
                else -> {}
            }
        }
    }

    private fun loadData() {
        binding.progressBar.visibility = android.view.View.VISIBLE
        viewModel.loadCalendarData()
    }

    private fun updateCalendarView(notes: List<com.example.plannerapp.data.models.Note>, habits: List<com.example.plannerapp.data.models.Habit>) {

    }

    private fun updateDayEvents() {
        val currentDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(currentDate.time)
        val events = viewModel.getEventsForDate(currentDateStr)
        displayEvents(events)
    }

    private fun filterByPeriod(period: String) {
        val filteredEvents = viewModel.filterEventsByPeriod(period, currentDate)
        displayEvents(filteredEvents)
    }

    private fun displayEvents(events: List<CalendarEvent>) {
        binding.eventsContainer.removeAllViews()

        if (events.isEmpty()) {
            val textView = android.widget.TextView(this).apply {
                text = "Нет событий на выбранную дату"
                setPadding(16, 16, 16, 16)
            }
            binding.eventsContainer.addView(textView)
        } else {
            events.forEach { event ->
                val eventView = createEventView(event)
                binding.eventsContainer.addView(eventView)
            }
        }
    }

    private fun createEventView(event: CalendarEvent): android.view.View {
        val view = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            setPadding(16, 8, 16, 8)
        }

        val colorView = android.view.View(this).apply {
            layoutParams = android.widget.LinearLayout.LayoutParams(8, android.widget.LinearLayout.LayoutParams.MATCH_PARENT).apply {
                setMargins(0, 0, 16, 0)
            }
            setBackgroundColor(event.color)
        }

        val textLayout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val titleView = android.widget.TextView(this).apply {
            text = event.title
            textSize = 16f
            setTextColor(android.graphics.Color.BLACK)
        }

        val typeView = android.widget.TextView(this).apply {
            text = when (event.type) {
                EventType.NOTE -> "Заметка"
                EventType.HABIT -> "Привычка"
            }
            textSize = 12f
            setTextColor(android.graphics.Color.GRAY)
        }

        textLayout.addView(titleView)
        textLayout.addView(typeView)

        view.addView(colorView)
        view.addView(textLayout)

        return view
    }
}
data class CalendarEvent(
    val id: Int,
    val title: String,
    val type: EventType,
    val date: String,
    val color: Int
)

enum class EventType {
    NOTE, HABIT
}

data class DayEvents(
    val date: String,
    val notes: List<com.example.plannerapp.data.models.Note>,
    val habits: List<com.example.plannerapp.data.models.Habit>
) {
    val allEvents: List<CalendarEvent> get() {
        val events = mutableListOf<CalendarEvent>()

        notes.forEach { note ->
            events.add(CalendarEvent(
                id = note.id,
                title = note.title,
                type = EventType.NOTE,
                date = note.noteDate,
                color = when (note.importance) {
                    1 -> android.graphics.Color.GREEN
                    2 -> android.graphics.Color.YELLOW
                    3 -> android.graphics.Color.RED
                    else -> android.graphics.Color.BLUE
                }
            ))
        }

        habits.forEach { habit ->
            events.add(CalendarEvent(
                id = habit.id,
                title = habit.title,
                type = EventType.HABIT,
                date = habit.startDate,
                color = android.graphics.Color.MAGENTA
            ))
        }

        return events
    }
}