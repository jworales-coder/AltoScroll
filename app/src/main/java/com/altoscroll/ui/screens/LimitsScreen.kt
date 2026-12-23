package com.altoscroll.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

    var minutes by remember(settings.dailyLimitMinutes) {
        mutableFloatStateOf(settings.dailyLimitMinutes.toFloat())
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Card(modifier = Modifier.padding(bottom = 16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Límite diario compartido", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text("${minutes.roundToInt()} minutos para todas las apps seleccionadas")
                Spacer(Modifier.height(16.dp))
                Slider(
                    value = minutes,
                    onValueChange = { minutes = it },
                    valueRange = 15f..480f,
                    steps = 30,
                    onValueChangeFinished = {
                        viewModel.setDailyLimit(minutes.roundToInt())
                    }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "El contador es compartido: el tiempo usado en cualquier app seleccionada descuenta del mismo límite.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (runtime.activeLock is LockState.TimeExhausted) {
            Card {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Bloqueo por tiempo agotado activo", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Puedes ajustar el límite para mañana, pero el bloqueo actual no se modificará hasta el reinicio diario."
                    )
                }
            }
        }
    }
}
