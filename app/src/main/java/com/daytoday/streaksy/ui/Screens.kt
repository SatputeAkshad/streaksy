package com.daytoday.streaksy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.daytoday.streaksy.data.Habit
import com.daytoday.streaksy.data.HabitCheckIn
import com.daytoday.streaksy.data.HabitPause
import com.daytoday.streaksy.data.computeStats
import com.daytoday.streaksy.data.isActive
import com.daytoday.streaksy.data.isScheduled
import com.daytoday.streaksy.data.weekdayIndex

private val ListPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp)

private fun doneDays(habit: Habit, checkIns: List<HabitCheckIn>): Set<Long> =
    checkIns.asSequence().filter { it.habitId == habit.id }.map { it.day }.toSet()

@Composable
fun TodayScreen(
    habits: List<Habit>,
    checkIns: List<HabitCheckIn>,
    pauses: List<HabitPause>,
    today: Long,
    onToggle: (Habit, Boolean) -> Unit,
    onOpen: (Habit) -> Unit,
) {
    val due = habits.filter { it.isActive && it.isScheduled(today, pauses) }
    val doneByHabit = due.associateWith { doneDays(it, checkIns) }
    val doneCount = doneByHabit.count { (_, days) -> today in days }
    LazyColumn(contentPadding = ListPadding) {
        item { ScreenTitle("Today", headerDate(today)) }
        if (habits.none { it.isActive }) {
            item { EmptyState("No habits yet", "Tap + to add one. Pick the weekdays it runs on and check it off each day.") }
            return@LazyColumn
        }
        if (due.isEmpty()) {
            item { EmptyState("Nothing scheduled today", "Enjoy the day off. Your streaks are safe.") }
            return@LazyColumn
        }
        item { ProgressTile(doneCount, due.size) }
        item { SectionHeader("Habits") }
        items(due, key = { it.id }) { h ->
            val days = doneByHabit.getValue(h)
            HabitRow(
                habit = h,
                done = today in days,
                streak = computeStats(h, pauses, days, today).current,
                onToggle = { onToggle(h, today in days) },
                onClick = { onOpen(h) },
            )
        }
    }
}

@Composable
fun InsightsScreen(
    habits: List<Habit>,
    checkIns: List<HabitCheckIn>,
    pauses: List<HabitPause>,
    today: Long,
    onOpen: (Habit) -> Unit,
) {
    val active = habits.filter { it.isActive }
    val done = active.associateWith { doneDays(it, checkIns) }
    val stats = active.associateWith { computeStats(it, pauses, done.getValue(it), today) }
    val weekDone = stats.values.sumOf { it.weekDone }
    val weekTotal = stats.values.sumOf { it.weekScheduled }
    val weekStart = today - weekdayIndex(today)

    LazyColumn(contentPadding = ListPadding) {
        item { ScreenTitle("Insights", "This week") }
        if (active.isEmpty()) {
            item { EmptyState("No data yet", "Add a habit and your weekly completion shows up here.") }
            return@LazyColumn
        }
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("COMPLETION", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            if (weekTotal == 0) "-" else "${weekDone * 100 / weekTotal}%",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            "  $weekDone of $weekTotal check-ins so far",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                    ProgressBar(if (weekTotal == 0) 0f else weekDone.toFloat() / weekTotal)
                    Text(
                        "LAST 4 WEEKS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(80.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        (3 downTo 0).forEach { back ->
                            val from = weekStart - 7L * back
                            val to = minOf(from + 6, today)
                            var s = 0
                            var d = 0
                            active.forEach { h ->
                                for (day in from..to) {
                                    if (h.isScheduled(day, pauses)) {
                                        s++
                                        if (day in done.getValue(h)) d++
                                    }
                                }
                            }
                            val f = if (s == 0) 0f else d.toFloat() / s
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height((8 + 40 * f).dp)
                                        .clip(MaterialTheme.shapes.small)
                                        .background(
                                            if (back == 0) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.primaryContainer
                                        ),
                                )
                                Text(
                                    "${(f * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        item { SectionHeader("By habit") }
        items(active, key = { it.id }) { h ->
            val s = stats.getValue(h)
            val days = done.getValue(h)
            val color = habitColor(h.color)
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                onClick = { onOpen(h) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(h.title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text("${s.weekPercent}%", style = MaterialTheme.typography.titleMedium, color = color)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        for (i in 0..6) {
                            val day = weekStart + i
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    WeekdayLetter[i],
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Box(
                                    Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                day in days -> color
                                                h.isScheduled(day, pauses) && day <= today ->
                                                    MaterialTheme.colorScheme.outlineVariant
                                                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                            }
                                        ),
                                )
                            }
                        }
                    }
                    Text(
                        "Streak ${daysLabel(s.current)} \u00B7 Best ${daysLabel(s.best)} \u00B7 30 days ${s.last30Percent}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun HabitsScreen(
    habits: List<Habit>,
    checkIns: List<HabitCheckIn>,
    pauses: List<HabitPause>,
    today: Long,
    onOpen: (Habit) -> Unit,
    onRestore: (Habit) -> Unit,
    onResume: (Habit) -> Unit,
) {
    val active = habits.filter { it.isActive }
    val paused = habits.filter { !it.archived && it.pausedSince != null }
    val archived = habits.filter { it.archived }
    LazyColumn(contentPadding = ListPadding) {
        item { ScreenTitle("Habits", "${active.size} active") }
        if (habits.isEmpty()) {
            item { EmptyState("No habits yet", "Tap + to create your first one.") }
        }
        items(active, key = { it.id }) { h ->
            HabitRow(
                h,
                done = false,
                streak = computeStats(h, pauses, doneDays(h, checkIns), today).current,
                onToggle = null,
                onClick = { onOpen(h) },
            )
        }
        if (paused.isNotEmpty()) {
            item { SectionHeader("Paused") }
            items(paused, key = { it.id }) { h ->
                HabitRow(h, done = false, streak = 0, onToggle = null, onClick = { onOpen(h) }, trailing = {
                    TextButton(onClick = { onResume(h) }, colors = ButtonDefaults.textButtonColors(contentColor = Dopamine.Ink)) { Text("Resume") }
                })
            }
        }
        if (archived.isNotEmpty()) {
            item { SectionHeader("Archived") }
            items(archived, key = { it.id }) { h ->
                HabitRow(h, done = false, streak = 0, onToggle = null, onClick = { onOpen(h) }, trailing = {
                    TextButton(onClick = { onRestore(h) }, colors = ButtonDefaults.textButtonColors(contentColor = Dopamine.Ink)) { Text("Restore") }
                })
            }
        }
    }
}
