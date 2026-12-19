package com.daytoday.streaksy.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.daytoday.streaksy.Reminders
import com.daytoday.streaksy.data.Habit
import com.daytoday.streaksy.data.HabitCheckIn
import com.daytoday.streaksy.data.HabitPause
import com.daytoday.streaksy.data.StreaksyDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class StreaksyViewModel(app: Application) : AndroidViewModel(app) {
    private val db = StreaksyDatabase.get(app)
    private val dao = db.dao()
    private val context = app.applicationContext

    val habits: StateFlow<List<Habit>> = dao.observeHabits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val checkIns: StateFlow<List<HabitCheckIn>> = dao.observeCheckIns()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val pauses: StateFlow<List<HabitPause>> = dao.observePauses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Today as an epoch day; refreshed whenever the app returns to the foreground. */
    val today = MutableStateFlow(LocalDate.now().toEpochDay())

    fun refreshDay() {
        today.value = LocalDate.now().toEpochDay()
    }

    init {
        // Rebook alarms in case the system dropped them.
        viewModelScope.launch(Dispatchers.IO) { Reminders.rescheduleAll(context) }
    }

    fun save(habit: Habit) = viewModelScope.launch {
        val saved = if (habit.id == 0L) habit.copy(id = dao.insertHabit(habit)) else habit.also { dao.updateHabit(it) }
        Reminders.schedule(context, saved)
    }

    fun delete(habit: Habit) = viewModelScope.launch {
        Reminders.cancel(context, habit.id)
        db.withTransaction {
            dao.deleteCheckInsFor(habit.id)
            dao.deletePausesFor(habit.id)
            dao.deleteHabit(habit)
        }
    }

    fun setArchived(habit: Habit, archived: Boolean) = save(habit.copy(archived = archived))

    fun pause(habit: Habit, today: Long) = save(habit.copy(pausedSince = today))

    /** End a pause: the days from when it began up to yesterday are remembered so they never count. */
    fun resume(habit: Habit, today: Long) = viewModelScope.launch {
        val since = habit.pausedSince ?: return@launch
        val resumed = habit.copy(pausedSince = null)
        db.withTransaction {
            if (since < today) dao.insertPause(HabitPause(habitId = habit.id, startDay = since, endDay = today - 1))
            dao.updateHabit(resumed)
        }
        Reminders.schedule(context, resumed)
    }

    /** Flip a habit done/not done on [day]. */
    fun toggle(habit: Habit, day: Long, currentlyDone: Boolean) = viewModelScope.launch {
        if (currentlyDone) dao.removeCheckIn(habit.id, day) else dao.addCheckIn(HabitCheckIn(habit.id, day))
    }
}
