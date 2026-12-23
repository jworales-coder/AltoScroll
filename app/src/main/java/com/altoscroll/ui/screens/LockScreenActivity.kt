package com.altoscroll.ui.screens

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.altoscroll.domain.LockState
import com.altoscroll.service.MonitoringService
import com.altoscroll.ui.theme.AltoScrollTheme
import com.altoscroll.util.TimeUtils
import kotlinx.coroutines.delay

class LockScreenActivity : ComponentActivity() {
    private var lockState by mutableStateOf<LockState?>(null)
    private val dismissReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) { finish() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureLockScreenWindow()
        lockState = parseLock(intent)
        setContent { AltoScrollTheme { LockScreenContent(lockState) } }
    }

    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); lockState = parseLock(intent) }

    override fun onStart() {
        super.onStart()
        ContextCompat.registerReceiver(this, dismissReceiver, IntentFilter(MonitoringService.ACTION_DISMISS_LOCK), ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onStop() { super.onStop(); runCatching { unregisterReceiver(dismissReceiver) } }

    private fun configureLockScreenWindow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true); setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
    }

    private fun parseLock(intent: Intent?): LockState? {
        val reason = intent?.getStringExtra(EXTRA_REASON) ?: return null
        return when (reason) {
            REASON_TIME -> LockState.TimeExhausted(System.currentTimeMillis())
            REASON_REST -> LockState.Rest("active", intent.getLongExtra(EXTRA_END_MILLIS, System.currentTimeMillis()), System.currentTimeMillis())
            else -> null
        }
    }

    companion object {
        private const val EXTRA_REASON = "extra_reason"
        private const val EXTRA_END_MILLIS = "extra_end_millis"
        private const val REASON_TIME = "time"
        private const val REASON_REST = "rest"
        fun createIntent(context: Context, lock: LockState): Intent {
            val intent = Intent(context, LockScreenActivity::class.java)
            when (lock) {
                is LockState.TimeExhausted -> intent.putExtra(EXTRA_REASON, REASON_TIME)
                is LockState.Rest -> { intent.putExtra(EXTRA_REASON, REASON_REST); intent.putExtra(EXTRA_END_MILLIS, lock.endMillis) }
            }
            return intent
        }
    }
}

@Composable
private fun LockScreenContent(lock: LockState?) {
    if (lock == null) return
    BackHandler(enabled = true) { }
    val now by produceState(System.currentTimeMillis()) { while (true) { delay(1_000L); value = System.currentTimeMillis() } }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.errorContainer).padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Filled.Lock, null, Modifier.size(72.dp), tint = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.height(24.dp))
            Text("AltoScroll", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.height(16.dp))
            when (lock) {
                is LockState.TimeExhausted -> {
                    Text("Límite diario agotado", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onErrorContainer)
                    Spacer(Modifier.height(8.dp))
                    Text("Has utilizado todo el tiempo permitido para hoy. El contador se restablecerá automáticamente mañana.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onErrorContainer)
                }
                is LockState.Rest -> {
                    Text("Horario de descanso activo", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onErrorContainer)
                    Spacer(Modifier.height(8.dp))
                    Text("No puedes usar las aplicaciones monitoreadas hasta las ${TimeUtils.formatTime(lock.endMillis)}.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onErrorContainer)
                    Spacer(Modifier.height(8.dp))
                    val remaining = (lock.endMillis - now).coerceAtLeast(0L)
                    Text("Tiempo restante: ${TimeUtils.formatDuration(remaining)}", color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("Esta pantalla no se puede cerrar, posponer ni ampliar.", textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}
