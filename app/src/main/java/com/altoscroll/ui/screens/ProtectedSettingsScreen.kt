package com.altoscroll.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.altoscroll.ui.viewmodel.AltoScrollViewModel
import kotlinx.coroutines.launch

@Composable
fun ProtectedSettingsScreen(viewModel: AltoScrollViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val runtime by viewModel.runtime.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var authenticated by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var newPin by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        if (!authenticated) {
            Card {
                Column(Modifier.padding(16.dp)) {
                    Text("Configuración protegida", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Introduce el PIN. El PIN por defecto es 1234.")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(pin, { pin = it }, label = { Text("PIN") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Button({ scope.launch { authenticated = viewModel.verifyPin(pin); if (!authenticated) message = "PIN incorrecto" } }) { Text("Entrar") }
                    message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        } else {
            Card {
                Column(Modifier.padding(16.dp)) {
                    Text("Control de monitoreo", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Activar o desactivar el control. Si hay un bloqueo activo, no se puede desactivar.")
                    Spacer(Modifier.height(8.dp))
                    Switch(settings.monitoringEnabled, { viewModel.setMonitoringEnabled(it) }, enabled = runtime.activeLock == null)
                    Spacer(Modifier.height(8.dp))
                    Text(if (runtime.activeLock != null) "Hay un bloqueo activo. Los cambios de configuración no lo modificarán." else "Sin bloqueos activos.", style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(16.dp))
            Card {
                Column(Modifier.padding(16.dp)) {
                    Text("Cambiar PIN", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(newPin, { newPin = it }, label = { Text("Nuevo PIN (mínimo 4 dígitos)") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Button({ scope.launch { message = if (viewModel.changePin(newPin)) "PIN actualizado" else "El PIN debe tener al menos 4 caracteres"; newPin = "" } }) { Text("Actualizar PIN") }
                    message?.let { Text(it) }
                }
            }
        }
    }
}
