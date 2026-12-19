package com.daytoday.streaksy.ui

import androidx.compose.ui.graphics.Color
import com.daytoday.streaksy.data.EVERY_DAY
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private val headerFormat = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())

fun headerDate(day: Long): String = LocalDate.ofEpochDay(day).format(headerFormat)

fun daysLabel(n: Int): String = if (n == 1) "1 day" else "$n days"

val WeekdayShort = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
val WeekdayLetter = listOf("M", "T", "W", "T", "F", "S", "S")

fun frequencyLabel(mask: Int): String = when (mask) {
    EVERY_DAY -> "Every day"
    0b0011111 -> "Weekdays"
    0b1100000 -> "Weekends"
    else -> WeekdayShort.filterIndexed { i, _ -> (mask shr i) and 1 == 1 }.joinToString(", ")
}

/** Minutes after midnight as a locale time, e.g. "9:00 AM". */
fun formatMinutes(minutes: Int): String =
    LocalTime.of(minutes / 60, minutes % 60).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))

val HabitPalette = listOf(
    Color(0xFFFF3D9A), // electric pink
    Color(0xFFC6FF2E), // acid lime
    Color(0xFF28E0FF), // cyan
    Color(0xFFFF8A1F), // orange
    Color(0xFF5B7BFF), // cobalt
    Color(0xFFB05CFF), // violet
)

fun habitColor(index: Int): Color = HabitPalette[Math.floorMod(index, HabitPalette.size)]
