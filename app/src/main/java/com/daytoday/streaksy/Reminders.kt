package com.daytoday.streaksy

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.daytoday.streaksy.data.Habit
import com.daytoday.streaksy.data.StreaksyDatabase
import com.daytoday.streaksy.data.runsOn
import com.daytoday.streaksy.data.weekdayIndex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

private const val CHANNEL_ID = "habit_reminders"
private const val EXTRA_HABIT_ID = "habitId"

object Reminders {
    private fun pendingIntent(context: Context, habitId: Long): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            habitId.toInt(),
            Intent(context, ReminderReceiver::class.java).putExtra(EXTRA_HABIT_ID, habitId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    /** Next occurrence of [minutes] after midnight that is still in the future. */
    private fun nextTrigger(minutes: Int): Long {
        val time = LocalTime.of(minutes / 60, minutes % 60)
        var at = LocalDateTime.of(LocalDate.now(), time)
        if (!at.isAfter(LocalDateTime.now())) at = at.plusDays(1)
        return at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    /** Book (or cancel, if there is no reminder, or the habit is archived or paused) one habit's alarm. */
    fun schedule(context: Context, habit: Habit) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pendingIntent(context, habit.id)
        val minutes = habit.reminderMinutes
        if (habit.archived || habit.pausedSince != null || minutes == null) {
            alarms.cancel(pi)
        } else {
            // Inexact alarm: needs no special permission, may drift a few minutes in Doze.
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTrigger(minutes), pi)
        }
    }

    fun cancel(context: Context, habitId: Long) {
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pendingIntent(context, habitId))
    }

    suspend fun rescheduleAll(context: Context) {
        StreaksyDatabase.get(context).dao().getReminderHabits().forEach { schedule(context, it) }
    }

    fun notify(context: Context, habit: Habit) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Habit reminders", NotificationManager.IMPORTANCE_DEFAULT),
        )
        val open = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(habit.title)
            .setContentText("Time for your habit. Keep the streak going.")
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(habit.id.toInt(), n)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted; nothing to show.
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_HABIT_ID, -1)
        if (id < 0) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = StreaksyDatabase.get(context).dao()
                val habit = dao.getHabit(id)
                if (habit != null && !habit.archived && habit.pausedSince == null && habit.reminderMinutes != null) {
                    val today = LocalDate.now().toEpochDay()
                    // Only nudge on a scheduled weekday while it's still undone; always book the next alarm.
                    if (habit.runsOn(weekdayIndex(today)) && today >= habit.startDay &&
                        dao.countCheckIn(id, today) == 0
                    ) Reminders.notify(context, habit)
                    Reminders.schedule(context, habit)
                }
            } finally {
                pending.finish()
            }
        }
    }
}

/** Alarms are wiped on reboot and app update, so rebook them. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Reminders.rescheduleAll(context)
            } finally {
                pending.finish()
            }
        }
    }
}
