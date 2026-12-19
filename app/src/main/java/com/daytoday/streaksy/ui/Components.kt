package com.daytoday.streaksy.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.daytoday.streaksy.data.Habit
import com.daytoday.streaksy.data.HabitPause
import com.daytoday.streaksy.data.HabitStats
import com.daytoday.streaksy.data.isScheduled
import com.daytoday.streaksy.data.weekdayIndex

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(start = 4.dp, top = 22.dp, bottom = 8.dp),
    )
}

@Composable
fun ScreenTitle(title: String, subtitle: String? = null) {
    Column(Modifier.padding(start = 4.dp, top = 24.dp, bottom = 12.dp)) {
        if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(title, style = MaterialTheme.typography.headlineLarge)
    }
}

@Composable
fun EmptyState(title: String, body: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Chunky check on a habit-coloured card: an ink ring when open, a solid ink disc with a tick in
 * the habit's colour when done. It pops with a spring every time it flips.
 */
@Composable
fun CheckCircle(done: Boolean, color: Color, onClick: () -> Unit) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(done) {
        if (done) {
            scale.snapTo(0.6f)
            scale.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = 380f))
        } else {
            scale.snapTo(1f)
        }
    }
    Box(
        modifier = Modifier
            .size(38.dp)
            .scale(scale.value)
            .clip(CircleShape)
            .then(
                if (done) Modifier.background(Dopamine.Ink)
                else Modifier.border(3.dp, Dopamine.Ink, CircleShape)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (done) {
            Icon(Icons.Filled.Check, contentDescription = "Undo", tint = color, modifier = Modifier.size(24.dp))
        }
    }
}

/** Sticker-style streak badge: white, tilted, ink text. */
@Composable
fun StreakChip(days: Int, @Suppress("UNUSED_PARAMETER") color: Color) {
    if (days <= 0) return
    Row(
        Modifier
            .rotate(-5f)
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .padding(start = 7.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Dopamine.Pink, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(2.dp))
        Text("$days", style = MaterialTheme.typography.titleMedium, color = Dopamine.Ink)
    }
}

@Composable
fun StatTile(label: String, value: String, modifier: Modifier = Modifier, accent: Boolean = false) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (accent) Dopamine.Lime else MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier,
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                label.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = if (accent) Dopamine.Ink else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                color = if (accent) Dopamine.Ink else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun StatsRow(stats: HabitStats) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatTile("Streak", daysLabel(stats.current), Modifier.weight(1f), accent = stats.current > 0)
        StatTile("Best", daysLabel(stats.best), Modifier.weight(1f))
        StatTile("This week", "${stats.weekPercent}%", Modifier.weight(1f))
    }
}

/** Fat rounded bar: hot gradient fill on a dim track. */
@Composable
fun ProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    track: Color = MaterialTheme.colorScheme.outlineVariant,
    fill: Brush = Brush.horizontalGradient(Dopamine.Hot),
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(CircleShape)
            .background(track),
    ) {
        if (fraction > 0f) {
            Box(
                Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(fill),
            )
        }
    }
}

/** Hero tile: hot gradient, huge number, ink text. */
@Composable
fun ProgressTile(done: Int, total: Int) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(Brush.linearGradient(listOf(Dopamine.Pink, Dopamine.Violet, Dopamine.Cobalt))),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("TODAY", style = MaterialTheme.typography.labelMedium, color = Dopamine.Ink)
            Row(verticalAlignment = Alignment.Bottom) {
                Text("$done", style = MaterialTheme.typography.displayMedium, color = Color.White)
                Text(
                    " / $total done",
                    style = MaterialTheme.typography.titleMedium,
                    color = Dopamine.Ink,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            ProgressBar(
                if (total == 0) 0f else done.toFloat() / total,
                track = Dopamine.Ink.copy(alpha = 0.35f),
                fill = Brush.horizontalGradient(listOf(Dopamine.Lime, Dopamine.Lime)),
            )
        }
    }
}

/** A chunky card filled with the habit's colour; dark ink text stays readable on every neon. */
@Composable
fun HabitRow(
    habit: Habit,
    done: Boolean,
    streak: Int,
    onToggle: (() -> Unit)?,
    onClick: () -> Unit,
    trailing: @Composable (() -> Unit)? = null,
) {
    val color = habitColor(habit.color)
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (done) color.copy(alpha = 0.55f) else color,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onToggle != null) {
                CheckCircle(done = done, color = color, onClick = onToggle)
            } else {
                Box(
                    Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Dopamine.Ink)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    habit.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = Dopamine.Ink,
                )
                val sub = listOfNotNull(
                    frequencyLabel(habit.frequencyMask),
                    habit.reminderMinutes?.let { formatMinutes(it) },
                ).joinToString(" \u00B7 ")
                Text(
                    sub,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Dopamine.Ink.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            StreakChip(streak, color)
            trailing?.invoke()
        }
    }
}

/**
 * Contribution-style heatmap: [weeks] columns of 7 days (Monday on top), last column the current
 * week. Filled cells are check-ins; faint cells are scheduled days that were missed.
 */
@Composable
fun Heatmap(habit: Habit, pauses: List<HabitPause>, done: Set<Long>, today: Long, color: Color, weeks: Int = 12) {
    val weekStart = today - weekdayIndex(today)
    val empty = MaterialTheme.colorScheme.outlineVariant
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(weeks) { w ->
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(7) { d ->
                    val day = weekStart - (weeks - 1 - w) * 7L + d
                    val cell = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(6.dp))
                    when {
                        day > today -> Box(cell)
                        day in done -> Box(cell.background(color))
                        habit.isScheduled(day, pauses) -> Box(cell.background(empty))
                        else -> Box(cell.background(empty.copy(alpha = 0.35f)))
                    }
                }
            }
        }
    }
}
