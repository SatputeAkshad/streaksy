package com.daytoday.streaksy.ui

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.daytoday.streaksy.data.EVERY_DAY
import com.daytoday.streaksy.data.Habit

/** Add (initial == null) or edit a habit in a bottom sheet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitEditorSheet(
    initial: Habit?,
    today: Long,
    onDismiss: () -> Unit,
    onSave: (Habit) -> Unit,
    onDelete: (Habit) -> Unit,
    onArchive: (Habit) -> Unit,
    onPause: (Habit) -> Unit,
    onResume: (Habit) -> Unit,
    onReminderEnabled: () -> Unit,
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var note by remember { mutableStateOf(initial?.note.orEmpty()) }
    var mask by remember { mutableStateOf(initial?.frequencyMask ?: EVERY_DAY) }
    var color by remember { mutableStateOf(initial?.color ?: 0) }
    var reminder by remember { mutableStateOf(initial?.reminderMinutes) }
    var confirmDelete by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(if (initial == null) "New habit" else "Edit habit", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Habit") },
                placeholder = { Text("e.g. Read 20 minutes") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )

            Text("REPEATS ON", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                WeekdayLetter.forEachIndexed { i, letter ->
                    FilterChip(
                        selected = (mask shr i) and 1 == 1,
                        onClick = { mask = mask xor (1 shl i) },
                        label = { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Text(letter) } },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Text("COLOUR", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                HabitPalette.forEachIndexed { i, c ->
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(c)
                            .then(if (i == color) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                            .clickable { color = i },
                    )
                }
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Reminder", style = MaterialTheme.typography.bodyLarge)
                    val r = reminder
                    if (r != null) {
                        Text(
                            formatMinutes(r) + " \u00B7 tap to change",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable {
                                TimePickerDialog(context, { _, h, m -> reminder = h * 60 + m }, r / 60, r % 60, false).show()
                            },
                        )
                    }
                }
                Switch(
                    checked = reminder != null,
                    onCheckedChange = { on ->
                        if (!on) reminder = null else {
                            onReminderEnabled()
                            reminder = 9 * 60
                            TimePickerDialog(context, { _, h, m -> reminder = h * 60 + m }, 9, 0, false).show()
                        }
                    },
                )
            }

            Button(
                enabled = title.isNotBlank() && mask != 0,
                onClick = {
                    val base = initial ?: Habit(title = "", startDay = today)
                    onSave(base.copy(title = title.trim(), note = note.trim(), frequencyMask = mask, color = color, reminderMinutes = reminder))
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (mask == 0) "Pick at least one day" else "Save") }

            if (initial != null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    if (initial.pausedSince != null) {
                        TextButton(onClick = { onResume(initial) }) { Text("Resume") }
                    } else if (!initial.archived) {
                        TextButton(onClick = { onPause(initial) }) { Text("Pause") }
                    }
                    if (!initial.archived) TextButton(onClick = { onArchive(initial) }) { Text("Archive") }
                    TextButton(onClick = { confirmDelete = !confirmDelete }) {
                        Text(if (confirmDelete) "Cancel" else "Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
                if (confirmDelete) {
                    TextButton(onClick = { onDelete(initial) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Delete habit and all history", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
