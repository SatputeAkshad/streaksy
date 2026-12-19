package com.daytoday.streaksy.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daytoday.streaksy.data.Habit

private enum class Tab(val label: String, val icon: ImageVector) {
    Today("Today", Icons.Filled.Bolt),
    Insights("Insights", Icons.Filled.Insights),
    Habits("Habits", Icons.AutoMirrored.Filled.ListAlt),
}

/** Wraps the habit being edited so "new habit" (null) is distinguishable from "nothing open". */
private data class EditorTarget(val habit: Habit?)

@Composable
fun StreaksyApp(vm: StreaksyViewModel, onRequestNotifications: () -> Unit = {}) {
    val habits by vm.habits.collectAsStateWithLifecycle()
    val checkIns by vm.checkIns.collectAsStateWithLifecycle()
    val pauses by vm.pauses.collectAsStateWithLifecycle()
    val today by vm.today.collectAsStateWithLifecycle()

    var tab by rememberSaveable { mutableStateOf(Tab.Today) }
    var editor by remember { mutableStateOf<EditorTarget?>(null) }
    var openId by rememberSaveable { mutableStateOf<Long?>(null) }

    val toggle = { h: Habit, done: Boolean -> vm.toggle(h, today, done); Unit }
    val open = { h: Habit -> openId = h.id }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = Dopamine.Card) {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Dopamine.Ink,
                            selectedTextColor = Dopamine.Lime,
                            indicatorColor = Dopamine.Lime,
                        ),
                    )
                }
            }
        },
        floatingActionButton = {
            if (tab != Tab.Insights) {
                FloatingActionButton(
                    onClick = { editor = EditorTarget(null) },
                    containerColor = Dopamine.Lime,
                    contentColor = Dopamine.Ink,
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "New habit")
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                Tab.Today -> TodayScreen(habits, checkIns, pauses, today, onToggle = toggle, onOpen = open)
                Tab.Insights -> InsightsScreen(habits, checkIns, pauses, today, onOpen = open)
                Tab.Habits -> HabitsScreen(
                    habits, checkIns, pauses, today,
                    onOpen = open,
                    onRestore = { vm.setArchived(it, false) },
                    onResume = { vm.resume(it, today) },
                )
            }
        }
    }

    val detail = habits.firstOrNull { it.id == openId }
    if (detail != null) {
        HabitCalendarScreen(
            habit = detail,
            pauses = pauses.filter { it.habitId == detail.id },
            done = checkIns.filter { it.habitId == detail.id }.map { it.day }.toSet(),
            today = today,
            onBack = { openId = null },
            onEdit = { editor = EditorTarget(detail) },
            onToggle = { day, isDone -> vm.toggle(detail, day, isDone) },
        )
    }

    editor?.let { target ->
        HabitEditorSheet(
            initial = target.habit,
            today = today,
            onDismiss = { editor = null },
            onSave = { vm.save(it); editor = null },
            onDelete = { vm.delete(it); editor = null; openId = null },
            onArchive = { vm.setArchived(it, true); editor = null; openId = null },
            onPause = { vm.pause(it, today); editor = null },
            onResume = { vm.resume(it, today); editor = null },
            onReminderEnabled = onRequestNotifications,
        )
    }
}
