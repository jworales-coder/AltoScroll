package com.altoscroll.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.altoscroll.domain.LockState
import com.altoscroll.ui.navigation.PermissionState
import com.altoscroll.ui.viewmodel.AltoScrollViewModel
import com.altoscroll.util.PermissionUtils
import com.altoscroll.util.TimeUtils

@Composable
fun HomeScreen(
    viewModel: AltoScrollViewModel,
    permissions: PermissionState,
    onOpenDiagnostics: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val runtime by viewModel.runtime.collectAsStateWithLifecycle()
    val serviceRunning by viewModel.serviceRunning.collectAsStateWithLifecycle()

    val limitMillis = settings.dailyLimitMinutes * 60_000L
    val progress = if (limitMillis > 0L) {
        (runtime.usedMillis.toFloat() / limitMillis).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Tiempo compartido", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    "${TimeUtils.formatDuration(runtime.usedMillis)} / ${TimeUtils.formatDuration(limitMillis)}",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Estado del control", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    when {
                        runtime.activeLock is LockState.TimeExhausted -> "Límite diario agotado"
                        runtime.activeLock is LockState.Rest -> "Horario de descanso activo"
                        serviceRunning -> "Servicio activo"
                        else -> "Servicio detenido"
                    }
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { viewModel.setMonitoringEnabled(!settings.monitoringEnabled) },
                    enabled = runtime.activeLock == null
                ) {
                    Text(if (settings.monitoringEnabled) "Desactivar control" else "Activar control")
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Permisos", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                PermissionRow("Acceso a uso de apps", permissions.usage) {
                    PermissionUtils.openUsageAccessSettings(context)
                }
                PermissionRow("Superposición", permissions.overlay) {
                    PermissionUtils.openOverlaySettings(context)
                }
                PermissionRow("Servicio de accesibilidad", permissions.accessibility) {
                    PermissionUtils.openAccessibilitySettings(context)
                }
            }
        }

        OutlinedButton(onClick = onOpenDiagnostics, modifier = Modifier.fillMaxWidth()) {
            Text("Abrir diagnóstico")
        }
    }
}

@Composable
private fun PermissionRow(
    title: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title)
        OutlinedButton(onClick = onClick) {
            Text(if (granted) "Concedido" else "Conceder")
        }
    }
}
