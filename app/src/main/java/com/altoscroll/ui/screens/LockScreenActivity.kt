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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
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
        override fun onReceive(context: Context?, intent: Intent?) {
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureLockScreenWindow()
        lockState = parseLock(intent)
        setContent {
            AltoScrollTheme {
                LockScreenContent(lockState)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        lockState = parseLock(intent)
    }

    override fun onStart() {
        super.onStart()
        ContextCompat.registerReceiver(
            this,
            dismissReceiver,
            IntentFilter(MonitoringService.ACTION_DISMISS_LOCK),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop() {
        super.onStop()
        runCatching { unregisterReceiver(dismissReceiver) }
    }

    private fun configureLockScreenWindow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
    }

    private fun parseLock(intent: Intent?): LockState? {
        val reason = intent?.getStringExtra(EXTRA_REASON) ?: return null
        return when (reason) {
            REASON_TIME -> LockState.TimeExhausted(System.currentTimeMillis())
            REASON_REST -> LockState.Rest(
                scheduleId = "active",
                endMillis = intent.getLongExtra(EXTRA_END_MILLIS, System.currentTimeMillis()),
                lockedAtMillis = System.currentTimeMillis()
            )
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
                is LockState.Rest -> {
                    intent.putExtra(EXTRA_REASON, REASON_REST)
                    intent.putExtra(EXTRA_END_MILLIS, lock.endMillis)
                }
            }
            return intent
        }
    }
}

@Composable
private fun LockScreenContent(lock: LockState?) {
    if (lock == null) return
    BackHandler(enabled = true) { }

    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            delay(1_000L)
            value = System.currentTimeMillis()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = "AltoScroll",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(Modifier.height(16.dp))
            when (lock) {
                is LockState.TimeExhausted -> {
                    Text(
                        text = "Límite diario agotado",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Has utilizado todo el tiempo permitido para hoy. El contador se restablecerá automáticamente mañana.",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }

                is LockState.Rest -> {
                    Text(
                        text = "Horario de descanso activo",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "No puedes usar las aplicaciones monitoreadas hasta las ${TimeUtils.formatTime(lock.endMillis)}.",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(Modifier.height(8.dp))
                    val remaining = (lock.endMillis - now).coerceAtLeast(0L)
                    Text(
                        text = "Tiempo restante: ${TimeUtils.formatDuration(remaining)}",
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = "Esta pantalla no se puede cerrar, posponer ni ampliar.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}
