package com.altoscroll.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.altoscroll.ui.viewmodel.AltoScrollViewModel
import com.altoscroll.util.TimeUtils

@Composable
fun HistoryScreen(viewModel: AltoScrollViewModel) {
    val usageLogs by viewModel.usageLogs.collectAsStateWithLifecycle()
    val lockEvents by viewModel.lockEvents.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        item {
            Text("Historial de uso", style = MaterialTheme.typography.titleMedium)
        }
        items(usageLogs, key = { it.id }) { log ->
            Card(modifier = Modifier.padding(vertical = 4.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(log.packageName, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "${TimeUtils.formatDateTime(log.startMillis)} · ${TimeUtils.formatDuration(log.durationMillis)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        item {
            Spacer(Modifier.height(16.dp))
            Text("Eventos de bloqueo", style = MaterialTheme.typography.titleMedium)
        }
        items(lockEvents, key = { it.id }) { event ->
            Card(modifier = Modifier.padding(vertical = 4.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(event.reason, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Inicio: ${TimeUtils.formatDateTime(event.lockedAtMillis)}" +
                            (event.endedAtMillis?.let { " · Fin: ${TimeUtils.formatDateTime(it)}" } ?: ""),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
