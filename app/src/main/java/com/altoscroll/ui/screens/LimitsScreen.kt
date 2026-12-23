package com.altoscroll.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.altoscroll.domain.LockState
import com.altoscroll.ui.viewmodel.AltoScrollViewModel
import kotlin.math.roundToInt

@Composable
fun LimitsScreen(viewModel: AltoScrollViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val runtime by viewModel.runtime.collectAsStateWithLifecycle()
    var minutes by remember(settings.dailyLimitMinutes) { mutableFloatStateOf(settings.dailyLimitMinutes.toFloat()) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Card(Modifier.padding(bottom = 16.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Límite diario compartido", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text("${minutes.roundToInt()} minutos para todas las apps seleccionadas")
                Spacer(Modifier.height(16.dp))
                Slider(minutes, { minutes = it }, 15f..480f, 30, onValueChangeFinished = { viewModel.setDailyLimit(minutes.roundToInt()) })
                Spacer(Modifier.height(8.dp))
                Text("El contador es compartido: el tiempo usado en cualquier app seleccionada descuenta del mismo límite.", style = MaterialTheme.typography.bodySmall)
            }
        }
        if (runtime.activeLock is LockState.TimeExhausted) {
            Card {
                Column(Modifier.padding(16.dp)) {
                    Text("Bloqueo por tiempo agotado activo", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Puedes ajustar el límite para mañana, pero el bloqueo actual no se modificará hasta el reinicio diario.")
                }
            }
        }
    }
}
