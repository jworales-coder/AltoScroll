package com.altoscroll.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altoscroll.ui.navigation.AltoScrollNavHost
import com.altoscroll.ui.navigation.PermissionState
import com.altoscroll.ui.theme.AltoScrollTheme
import com.altoscroll.ui.viewmodel.AltoScrollViewModel
import com.altoscroll.util.PermissionUtils

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AltoScrollTheme {
                val context = LocalContext.current
                val viewModel: AltoScrollViewModel = viewModel()
                val lifecycleOwner = LocalLifecycleOwner.current
                var permissionRefresh by remember { mutableIntStateOf(0) }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            permissionRefresh++
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                val permissions = remember(permissionRefresh) {
                    PermissionState(
                        usage = PermissionUtils.hasUsageStatsPermission(context),
                        overlay = PermissionUtils.hasOverlayPermission(context),
                        accessibility = PermissionUtils.isAccessibilityServiceEnabled(context)
                    )
                }

                AltoScrollNavHost(viewModel = viewModel, permissions = permissions)
            }
        }
    }
}
