package com.altoscroll.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.altoscroll.domain.AppInfo
import com.altoscroll.ui.viewmodel.AltoScrollViewModel

@Composable
fun AppSelectionScreen(viewModel: AltoScrollViewModel) {
    val apps by viewModel.installedApps.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        item { Text("Selecciona las aplicaciones bajo control", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 12.dp)) }
        items(apps, key = { it.packageName }) { app ->
            AppRow(app, app.packageName in settings.monitoredPackages) { viewModel.toggleApp(app.packageName) }
        }
    }
}

@Composable
private fun AppRow(app: AppInfo, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val bitmap = remember(app.icon) { app.icon?.toBitmap(48, 48)?.asImageBitmap() }
    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        if (bitmap != null) Image(bitmap, null, Modifier.size(40.dp))
        Spacer(Modifier.size(12.dp))
        Text(app.label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Checkbox(checked, onCheckedChange)
    }
}
