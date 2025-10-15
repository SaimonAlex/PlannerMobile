package com.example.plannerapp.ui.calendar

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plannerapp.data.models.Result
import com.example.plannerapp.data.repository.HabitRepository
import com.example.plannerapp.data.repository.NoteRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class CalendarData(
    val notes: List<com.example.plannerapp.data.models.Note>,
    val habits: List<com.example.plannerapp.data.models.Habit>
)

class CalendarViewModel : ViewModel() {
    private val noteRepository = NoteRepository()
    private val habitRepository = HabitRepository()

    private val _calendarData = MutableLiveData<Result<CalendarData>>()
    val calendarData: LiveData<Result<CalendarData>> = _calendarData

    private var allNotes = emptyList<com.example.plannerapp.data.models.Note>()
    private var allHabits = emptyList<com.example.plannerapp.data.models.Habit>()

    fun loadCalendarData() {
        viewModelScope.launch {
            _calendarData.value = Result.Loading

            try {
                val notesDeferred = async { noteRepository.getNotes() }
                val habitsDeferred = async { habitRepository.getHabits() }

                val notesResult = notesDeferred.await()
                val habitsResult = habitsDeferred.await()

                when {
                    notesResult is Result.Success && habitsResult is Result.Success -> {
                        allNotes = notesResult.data
                        allHabits = habitsResult.data
                        _calendarData.value = Result.Success(CalendarData(notesResult.data, habitsResult.data))

                        android.util.Log.d("CalendarVM", "Successfully loaded:")
                        android.util.Log.d("CalendarVM", "- ${notesResult.data.size} notes")
                        android.util.Log.d("CalendarVM", "- ${habitsResult.data.size} habits")

                        habitsResult.data.forEach { habit ->
                            android.util.Log.d("CalendarVM", "Habit: ${habit.title}, Start: ${habit.startDate}, End: ${habit.endDate}, Freq: ${habit.frequency}")
                        }
                    }
                    notesResult is Result.Error -> {
                        android.util.Log.e("CalendarVM", "Notes error: ${notesResult.exception.message}")
                        _calendarData.value = Result.Error(notesResult.exception)
                    }
                    habitsResult is Result.Error -> {
                        android.util.Log.e("CalendarVM", "Habits error: ${habitsResult.exception.message}")
                        _calendarData.value = Result.Error(habitsResult.exception)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("CalendarVM", "Unexpected error: ${e.message}")
                _calendarData.value = Result.Error(Exception("Неожиданная ошибка: ${e.message}"))
            }
        }
    }

    fun getEventsForDate(date: String): List<CalendarEvent> {
        android.util.Log.d("CalendarVM", "Getting events for date: $date")

        android.util.Log.d("CalendarVM", "All notes:")
        allNotes.forEach { note ->
            android.util.Log.d("CalendarVM", "- Note: ${note.title}, date: ${note.noteDate}")
        }

        val dayNotes = allNotes.filter { note ->
            val noteDateNormalized = if (note.noteDate.contains("T")) {
                note.noteDate.substring(0, 10)
            } else {
                note.noteDate
            }
            val matches = noteDateNormalized == date
            if (matches) android.util.Log.d("CalendarVM", "Note match: ${note.title} on ${note.noteDate} -> $noteDateNormalized")
            matches
        }

        val dayHabits = allHabits.filter { habit ->
            val matches = isHabitDueOnDate(habit, date)
            if (matches) android.util.Log.d("CalendarVM", "Habit match: ${habit.title} (freq: ${habit.frequency}) for $date")
            matches
        }

        val dayEvents = DayEvents(
            date = date,
            notes = dayNotes,
            habits = dayHabits
        )

        android.util.Log.d("CalendarVM", "Found ${dayNotes.size} notes and ${dayHabits.size} habits for $date")
        return dayEvents.allEvents
    }

    fun filterEventsByPeriod(period: String, currentDate: Calendar): List<CalendarEvent> {
        android.util.Log.d("CalendarVM", "Filtering events by period: $period")
        val events = mutableListOf<CalendarEvent>()

        when (period) {
            "day" -> {
                val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(currentDate.time)
                events.addAll(getEventsForDate(dateStr))
            }
            "week" -> {
                val weekEvents = getEventsForWeek(currentDate)
                events.addAll(weekEvents)
            }
            "month" -> {
                val monthEvents = getEventsForMonth(currentDate)
                events.addAll(monthEvents)
            }
            "year" -> {
                val yearEvents = getEventsForYear(currentDate)
                events.addAll(yearEvents)
            }
        }

        android.util.Log.d("CalendarVM", "Filtered ${events.size} events for period: $period")
        return events
    }

    private fun getEventsForWeek(calendar: Calendar): List<CalendarEvent> {
        val events = mutableListOf<CalendarEvent>()
        val weekCalendar = calendar.clone() as Calendar

        weekCalendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

        for (i in 0 until 7) {
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(weekCalendar.time)
            events.addAll(getEventsForDate(dateStr))
            weekCalendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        return events
    }

    private fun getEventsForMonth(calendar: Calendar): List<CalendarEvent> {
        val events = mutableListOf<CalendarEvent>()
        val monthCalendar = calendar.clone() as Calendar

        monthCalendar.set(Calendar.DAY_OF_MONTH, 1)

        val daysInMonth = monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        for (i in 1..daysInMonth) {
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(monthCalendar.time)
            events.addAll(getEventsForDate(dateStr))
            monthCalendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        return events
    }

    private fun getEventsForYear(calendar: Calendar): List<CalendarEvent> {
        val events = mutableListOf<CalendarEvent>()
        val yearCalendar = calendar.clone() as Calendar

        yearCalendar.set(Calendar.MONTH, Calendar.JANUARY)
        yearCalendar.set(Calendar.DAY_OF_MONTH, 1)

        for (month in 0 until 12) {
            yearCalendar.set(Calendar.MONTH, month)
            val monthEvents = getEventsForMonth(yearCalendar)
            events.addAll(monthEvents)
        }

        return events
    }

    private fun isHabitDueOnDate(habit: com.example.plannerapp.data.models.Habit, date: String): Boolean {
        if (!habit.isActive) {
            android.util.Log.d("CalendarVM", "Habit ${habit.title} is not active")
            return false
        }

        val targetDate = parseDate(date) ?: return false
        val startDate = habit.startDateAsDate ?: return false

        if (targetDate.before(startDate)) {
            android.util.Log.d("CalendarVM", "Habit ${habit.title}: $date is before start date ${habit.startDate}")
            return false
        }

        habit.endDateAsDate?.let { endDate ->
            if (targetDate.after(endDate)) {
                android.util.Log.d("CalendarVM", "Habit ${habit.title}: $date is after end date ${habit.endDate}")
                return false
            }
        }

        return when (habit.frequency) {
            1 -> isDailyHabitDue(habit, targetDate, startDate) // Daily
            2 -> isWeeklyHabitDue(habit, targetDate, startDate) // Weekly
            3 -> isMonthlyHabitDue(habit, targetDate, startDate) // Monthly
            4 -> isYearlyHabitDue(habit, targetDate, startDate) // Yearly
            else -> {
                android.util.Log.w("CalendarVM", "Unknown frequency ${habit.frequency} for habit ${habit.title}")
                false
            }
        }
    }

    private fun isDailyHabitDue(habit: com.example.plannerapp.data.models.Habit, targetDate: Date, startDate: Date): Boolean {
        val daysBetween = daysBetween(startDate, targetDate)
        val isDue = daysBetween >= 0
        android.util.Log.d("CalendarVM", "Daily habit ${habit.title}: days between = $daysBetween, due = $isDue")
        return isDue
    }

    private fun isWeeklyHabitDue(habit: com.example.plannerapp.data.models.Habit, targetDate: Date, startDate: Date): Boolean {

        val calendar = Calendar.getInstance().apply { time = targetDate }
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        val adjustedDayOfWeek = if (dayOfWeek == 1) 7 else dayOfWeek - 1

        val selectedDays = habit.selectedDays.split(",").map { it.trim().toIntOrNull() ?: 0 }
        val isDue = selectedDays.contains(adjustedDayOfWeek) && !targetDate.before(startDate)

        android.util.Log.d("CalendarVM", "Weekly habit ${habit.title}: day=$adjustedDayOfWeek, selected=$selectedDays, due=$isDue")
        return isDue
    }

    private fun isMonthlyHabitDue(habit: com.example.plannerapp.data.models.Habit, targetDate: Date, startDate: Date): Boolean {
        val startCal = Calendar.getInstance().apply { time = startDate }
        val targetCal = Calendar.getInstance().apply { time = targetDate }

        val isDue = startCal.get(Calendar.DAY_OF_MONTH) == targetCal.get(Calendar.DAY_OF_MONTH) &&
                !targetDate.before(startDate)

        android.util.Log.d("CalendarVM", "Monthly habit ${habit.title}: startDay=${startCal.get(Calendar.DAY_OF_MONTH)}, targetDay=${targetCal.get(Calendar.DAY_OF_MONTH)}, due=$isDue")
        return isDue
    }

    private fun isYearlyHabitDue(habit: com.example.plannerapp.data.models.Habit, targetDate: Date, startDate: Date): Boolean {
        val startCal = Calendar.getInstance().apply { time = startDate }
        val targetCal = Calendar.getInstance().apply { time = targetDate }

        val isDue = startCal.get(Calendar.DAY_OF_MONTH) == targetCal.get(Calendar.DAY_OF_MONTH) &&
                startCal.get(Calendar.MONTH) == targetCal.get(Calendar.MONTH) &&
                !targetDate.before(startDate)

        android.util.Log.d("CalendarVM", "Yearly habit ${habit.title}: due=$isDue")
        return isDue
    }

    private fun parseDate(dateString: String): Date? {
        return try {
            val formats = arrayOf("yyyy-MM-dd", "yyyy-MM-dd'T'HH:mm:ss")
            for (format in formats) {
                try {
                    return SimpleDateFormat(format, Locale.getDefault()).parse(dateString)
                } catch (e: Exception) {
                    continue
                }
            }
            android.util.Log.e("CalendarVM", "Error parsing date: $dateString - no matching format")
            null
        } catch (e: Exception) {
            android.util.Log.e("CalendarVM", "Error parsing date: $dateString - ${e.message}")
            null
        }
    }

    private fun daysBetween(startDate: Date, endDate: Date): Long {
        val diff = endDate.time - startDate.time
        return diff / (24 * 60 * 60 * 1000)
    }
}