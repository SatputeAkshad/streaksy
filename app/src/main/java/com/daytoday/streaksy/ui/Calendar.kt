package com.daytoday.streaksy.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.daytoday.streaksy.data.Habit
import com.daytoday.streaksy.data.HabitPause
import com.daytoday.streaksy.data.computeStats
import com.daytoday.streaksy.data.isScheduled
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/** Full-screen detail for one habit: stats, month calendar (tap a day to fix a check-in), heatmap. */
@Composable
fun HabitCalendarScreen(
    habit: Habit,
    pauses: List<HabitPause>,
    done: Set<Long>,
    today: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onToggle: (day: Long, currentlyDone: Boolean) -> Unit,
) {
    BackHandler(onBack = onBack)
    val color = habitColor(habit.color)
    val stats = computeStats(habit, pauses, done, today)
    val thisMonth = YearMonth.from(LocalDate.ofEpochDay(today))
    var month by remember { mutableStateOf(thisMonth) }

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(
            Modifier
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Column(Modifier.weight(1f)) {
                    Text(habit.title, style = MaterialTheme.typography.titleLarge, color = color)
                    Text(
                        frequencyLabel(habit.frequencyMask) + if (habit.pausedSince != null) " \u00B7 Paused" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "Edit habit") }
            }
            Box(Modifier.padding(top = 12.dp)) { StatsRow(stats) }

            SectionHeader("Calendar")
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { month = month.minusMonths(1) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                }
                Text(
                    month.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) + " " + month.year,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { month = month.plusMonths(1) }, enabled = month < thisMonth) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                }
            }
            Row(Modifier.fillMaxWidth()) {
                WeekdayLetter.forEach {
                    Text(
                        it,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            val lead = month.atDay(1).dayOfWeek.value - 1
            val length = month.lengthOfMonth()
            Column(Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat((lead + length + 6) / 7) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(7) { col ->
                            val n = row * 7 + col - lead + 1
                            if (n < 1 || n > length) {
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            } else {
                                val day = month.atDay(n).toEpochDay()
                                DayCell(
                                    number = n,
                                    isDone = day in done,
                                    scheduled = habit.isScheduled(day, pauses),
                                    isFuture = day > today,
                                    isToday = day == today,
                                    editable = day <= today && day >= habit.startDay,
                                    color = color,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onToggle(day, day in done) },
                                )
                            }
                        }
                    }
                }
            }
            SectionHeader("Last 12 weeks")
            Heatmap(habit, pauses, done, today, color)
        }
    }
}

@Composable
private fun DayCell(
    number: Int,
    isDone: Boolean,
    scheduled: Boolean,
    isFuture: Boolean,
    isToday: Boolean,
    editable: Boolean,
    color: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val base = modifier
        .aspectRatio(1f)
        .clip(CircleShape)
        .then(
            when {
                isDone -> Modifier.background(color)
                scheduled && !isFuture -> Modifier.background(MaterialTheme.colorScheme.outlineVariant)
                else -> Modifier
            }
        )
        .then(if (isToday) Modifier.border(1.5.dp, color, CircleShape) else Modifier)
        .then(if (editable) Modifier.clickable(onClick = onClick) else Modifier)
    Box(base, contentAlignment = Alignment.Center) {
        Text(
            "$number",
            style = MaterialTheme.typography.bodyMedium,
            color = when {
                isDone -> MaterialTheme.colorScheme.onPrimary
                isFuture || !scheduled -> MaterialTheme.colorScheme.outline
                else -> MaterialTheme.colorScheme.onSurface
            },
        )
    }
}
