package dev.sebesta.dastlauncher.feature.glance.summary.digest

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

@Stable
class SummaryNotificationPermission internal constructor(
    val granted: Boolean,
    private val launch: () -> Unit,
) {
    fun request() = launch()
}

@Composable
fun rememberSummaryNotificationPermission(onResult: (Boolean) -> Unit): SummaryNotificationPermission {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(context.hasNotificationPermission()) }
    val currentOnResult by rememberUpdatedState(onResult)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { granted = context.hasNotificationPermission() }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { result ->
        granted = result && context.summaryChannelAvailable()
        currentOnResult(granted)
    }
    return remember(granted, launcher) {
        SummaryNotificationPermission(granted) {
            when {
                granted -> currentOnResult(true)
                context.canPostNotifications() -> currentOnResult(false)
                else -> launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

private fun Context.hasNotificationPermission() = canPostNotifications() && summaryChannelAvailable()

internal fun Context.summaryChannelAvailable(): Boolean {
    val manager = NotificationManagerCompat.from(this)
    return manager.areNotificationsEnabled() &&
        manager.getNotificationChannel(AndroidSummaryNotifier.CHANNEL_ID)?.importance !=
        NotificationManager.IMPORTANCE_NONE
}

private fun Context.canPostNotifications(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
