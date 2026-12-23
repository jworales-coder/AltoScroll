package com.altoscroll.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.altoscroll.domain.RestSchedule
import com.altoscroll.ui.viewmodel.AltoScrollViewModel
import com.altoscroll.util.TimeUtils

@Composable
fun RestScheduleScreen(viewModel: AltoScrollViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedDays by remember { mutableStateOf(setOf(1, 2, 3, 4, 5)) }
    var startMinute by remember { mutableIntStateOf(9 * 60) }
    var endMinute by remember { mutableIntStateOf(22 * 60) }

    val dayLabels = listOf(
        1 to "L", 2 to "M", 3 to "X", 4 to "J", 5 to "V", 6 to "S", 7 to "D"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Nuevo horario de descanso", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        dayLabels.forEach { (day, label) ->
                            FilterChip(
                                selected = day in selectedDays,
                                onClick = {
                                    selectedDays = if (day in selectedDays) {
                                        selectedDays - day
                                    } else {
                                        selectedDays + day
                                    }
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            TimePickerDialog(
                                context,
                                { _, hour, minute -> startMinute = hour * 60 + minute },
                                startMinute / 60,
                                startMinute % 60,
                                true
                            ).show()
                        }) {
                            Text("Inicio ${TimeUtils.formatMinuteOfDay(startMinute)}")
                        }
                        OutlinedButton(onClick = {
                            TimePickerDialog(
                                context,
                                { _, hour, minute -> endMinute = hour * 60 + minute },
                                endMinute / 60,
                                endMinute % 60,
                                true
                            ).show()
                        }) {
                            Text("Fin ${TimeUtils.formatMinuteOfDay(endMinute)}")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            viewModel.addRestSchedule(selectedDays, startMinute, endMinute)
                        },
                        enabled = selectedDays.isNotEmpty()
                    ) {
                        Text("Añadir horario")
                    }
                }
            }
        }

        items(settings.restSchedules, key = { it.id }) { schedule ->
            RestScheduleRow(
                schedule = schedule,
                onToggle = { viewModel.toggleRestSchedule(schedule.id) },
                onDelete = { viewModel.removeRestSchedule(schedule.id) }
            )
        }
    }
}

@Composable
private fun RestScheduleRow(
    schedule: RestSchedule,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Días ${schedule.daysOfWeek.sorted().joinToString(",")} · " +
                        "${TimeUtils.formatMinuteOfDay(schedule.startMinute)} - " +
                        "${TimeUtils.formatMinuteOfDay(schedule.endMinute)}"
                )
                Text(
                    if (schedule.enabled) "Activo" else "Desactivado",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Switch(checked = schedule.enabled, onCheckedChange = { onToggle() })
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
            }
        }
    }
}
