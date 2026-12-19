# Streaksy

Tiny wins, visible momentum. A lightweight habit tracker for routines like coding, reading, exercise, hydration and sleep. Theme: Dopamine Maximalism (deep indigo canvas, saturated neon habit colours, gradient hero tile, chunky rounded cards, sticker streak badges, bouncy check-ins). Native Android (Kotlin, Jetpack Compose, Material 3, Room). Offline-first: all data stays on the device. Sibling of Dayglow and Ember.

## Preview

![Streaksy screens: Today, Habit calendar and Insights](docs/screens.svg)

*Illustration of the Today, Habit calendar and Insights screens.*

## Screens
- **Today**: progress tile and one row per habit scheduled today, with one-tap complete / undo and current streak
- **Habit calendar** (tap a habit): current / best streak, this-week %, month calendar (tap a past day to fix a check-in), 12-week heatmap
- **Insights**: this week's completion, last 4 weeks, per-habit week dots, streak and 30-day rate
- **Habits**: active, paused and archived habits
- Habit editor (bottom sheet): title, note, weekdays, colour, reminder time, pause / archive / delete

## Rules
- Frequency is a weekday set (Mon..Sun). Days off neither add to nor break a streak.
- A streak only breaks after a full scheduled day is missed; today being undone yet does not break it.
- Pause hides a habit and freezes its streak: paused days are skipped, never counted as misses. Archive keeps all history. Only Delete removes it.
- Reminders fire on scheduled weekdays, only if the habit is still undone, and stop while paused or archived.

## Data model
`Habit(id, title, note, frequencyMask, startDay, reminderMinutes, color, archived, pausedSince)`, `HabitCheckIn(habitId, day)` (a row means completed; undo deletes it), `HabitPause(habitId, startDay, endDay)`.

## Build
Requires JDK 17 and the Android SDK (platform 36). `local.properties` points at the SDK.

```powershell
.\gradlew.bat assembleDebug
```

APK: `app\build\outputs\apk\debug\app-debug.apk`

## Later upgrades
Home-screen widget, flexible goals (e.g. 3 times a week), export of habit history, optional backup. Reminders use AlarmManager rather than WorkManager, and theme settings (DataStore) are not built.
