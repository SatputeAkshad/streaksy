package com.daytoday.streaksy.data

/** Monday-based weekday index (Mon = 0 ... Sun = 6). Epoch day 0 was a Thursday. */
fun weekdayIndex(day: Long): Int = Math.floorMod(day + 3, 7L).toInt()

fun Habit.runsOn(weekday: Int): Boolean = (frequencyMask shr weekday) and 1 == 1

/** Is [day] a day this habit is expected to be done: after its start, on a chosen weekday, and not paused? */
fun Habit.isScheduled(day: Long, pauses: List<HabitPause>): Boolean {
    if (day < startDay || !runsOn(weekdayIndex(day))) return false
    if (pausedSince != null && day >= pausedSince) return false
    return pauses.none { it.habitId == id && day in it.startDay..it.endDay }
}

data class HabitStats(
    val current: Int,
    val best: Int,
    val weekDone: Int,
    val weekScheduled: Int,
    val last30Done: Int,
    val last30Scheduled: Int,
) {
    val weekPercent: Int get() = if (weekScheduled == 0) 0 else weekDone * 100 / weekScheduled
    val last30Percent: Int get() = if (last30Scheduled == 0) 0 else last30Done * 100 / last30Scheduled
}

/**
 * Streaks count scheduled days only: a day off neither adds to nor breaks a streak. If today is
 * scheduled but not done yet the streak counts up to yesterday, so it only breaks after a missed day.
 */
fun computeStats(habit: Habit, pauses: List<HabitPause>, done: Set<Long>, today: Long): HabitStats {
    var run = 0
    var best = 0
    var d = habit.startDay
    while (d <= today) {
        if (habit.isScheduled(d, pauses)) {
            if (d in done) {
                run++
                if (run > best) best = run
            } else if (d != today) {
                run = 0
            }
        }
        d++
    }
    fun window(from: Long): Pair<Int, Int> {
        var scheduled = 0
        var completed = 0
        for (day in from..today) {
            if (habit.isScheduled(day, pauses)) {
                scheduled++
                if (day in done) completed++
            }
        }
        return completed to scheduled
    }
    val (wd, ws) = window(today - weekdayIndex(today))
    val (md, ms) = window(today - 29)
    return HabitStats(run, best, wd, ws, md, ms)
}

/** Habits that are neither archived nor paused. */
val Habit.isActive: Boolean get() = !archived && pausedSince == null
