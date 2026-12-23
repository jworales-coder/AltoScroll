package com.altoscroll.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.altoscroll.ui.viewmodel.AltoScrollViewModel
import com.altoscroll.util.TimeUtils

@Composable
fun HistoryScreen(viewModel: AltoScrollViewModel) {
    val usageLogs by viewModel.usageLogs.collectAsStateWithLifecycle()
    val lockEvents by viewModel.lockEvents.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        item { Text("Historial de uso", style = MaterialTheme.typography.titleMedium) }
        items(usageLogs, key = { it.id }) { log ->
            Card(Modifier.padding(vertical = 4.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Text(log.packageName, style = MaterialTheme.typography.bodyMedium)
                    Text("${TimeUtils.formatDateTime(log.startMillis)} · ${TimeUtils.formatDuration(log.durationMillis)}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)); Text("Eventos de bloqueo", style = MaterialTheme.typography.titleMedium) }
        items(lockEvents, key = { it.id }) { event ->
            Card(Modifier.padding(vertical = 4.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Text(event.reason, style = MaterialTheme.typography.bodyMedium)
                    Text("Inicio: ${TimeUtils.formatDateTime(event.lockedAtMillis)}" + (event.endedAtMillis?.let { " · Fin: ${TimeUtils.formatDateTime(it)}" } ?: ""), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
