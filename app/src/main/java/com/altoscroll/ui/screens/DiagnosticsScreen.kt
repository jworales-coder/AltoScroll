package com.altoscroll.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.altoscroll.ui.navigation.PermissionState
import com.altoscroll.ui.viewmodel.AltoScrollViewModel
import com.altoscroll.util.TimeUtils

@Composable
fun DiagnosticsScreen(viewModel: AltoScrollViewModel, permissions: PermissionState) {
    val serviceRunning by viewModel.serviceRunning.collectAsStateWithLifecycle()
    val runtime by viewModel.runtime.collectAsStateWithLifecycle()
    val errors by viewModel.errors.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Card {
            Column(Modifier.padding(16.dp)) {
                Text("Diagnóstico del servicio", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text("Servicio en ejecución: ${if (serviceRunning) "Sí" else "No"}")
                Text("Uso de estadísticas: ${if (permissions.usage) "Concedido" else "Denegado"}")
                Text("Superposición: ${if (permissions.overlay) "Concedido" else "Denegado"}")
                Text("Accesibilidad: ${if (permissions.accessibility) "Concedido" else "Denegado"}")
                Text("Último latido: ${TimeUtils.formatDateTime(runtime.lastHeartbeatMillis)}")
                Text("Errores registrados: ${errors.size}")
                Spacer(Modifier.height(8.dp))
                Button({ viewModel.restartMonitoring() }) { Text("Reiniciar servicio") }
            }
        }
        if (errors.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text("Últimos errores", style = MaterialTheme.typography.titleMedium)
            errors.take(5).forEach { error ->
                Card(Modifier.padding(vertical = 4.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(TimeUtils.formatDateTime(error.timestamp), style = MaterialTheme.typography.bodySmall)
                        Text(error.message, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
