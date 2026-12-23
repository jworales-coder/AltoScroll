package com.altoscroll.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.altoscroll.domain.RestSchedule
import com.altoscroll.ui.viewmodel.AltoScrollViewModel
import com.altoscroll.util.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestScheduleScreen(viewModel: AltoScrollViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var selectedDays by remember { mutableStateOf(setOf(1, 2, 3, 4, 5)) }
    var startMinute by remember { mutableIntStateOf(9 * 60) }
    var endMinute by remember { mutableIntStateOf(22 * 60) }
    val dayLabels = listOf(1 to "L", 2 to "M", 3 to "X", 4 to "J", 5 to "V", 6 to "S", 7 to "D")

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card {
                Column(Modifier.padding(16.dp)) {
                    Text("Nuevo horario de descanso", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        dayLabels.forEach { (day, label) ->
                            FilterChip(selectedDays.contains(day), { selectedDays = if (day in selectedDays) selectedDays - day else selectedDays + day }, label = { Text(label) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton({ TimePickerDialog(context, { _, h, m -> startMinute = h * 60 + m }, startMinute / 60, startMinute % 60, true).show() }) {
                            Text("Inicio ${TimeUtils.formatMinuteOfDay(startMinute)}")
                        }
                        OutlinedButton({ TimePickerDialog(context, { _, h, m -> endMinute = h * 60 + m }, endMinute / 60, endMinute % 60, true).show() }) {
                            Text("Fin ${TimeUtils.formatMinuteOfDay(endMinute)}")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { viewModel.addRestSchedule(selectedDays, startMinute, endMinute) }, enabled = selectedDays.isNotEmpty()) { Text("Añadir horario") }
                }
            }
        }
        items(settings.restSchedules, key = { it.id }) { schedule ->
            RestScheduleRow(schedule, { viewModel.toggleRestSchedule(schedule.id) }, { viewModel.removeRestSchedule(schedule.id) })
        }
    }
}

@Composable
private fun RestScheduleRow(schedule: RestSchedule, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Días ${schedule.daysOfWeek.sorted().joinToString(",")} · ${TimeUtils.formatMinuteOfDay(schedule.startMinute)} - ${TimeUtils.formatMinuteOfDay(schedule.endMinute)}")
                Text(if (schedule.enabled) "Activo" else "Desactivado", style = MaterialTheme.typography.bodySmall)
            }
            Switch(schedule.enabled, { onToggle() })
            IconButton(onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Eliminar") }
        }
    }
}
