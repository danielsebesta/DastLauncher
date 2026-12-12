package dev.sebesta.dastlauncher.core.designsystem.theme

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.PowerManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/** Whether battery saver is on, now and after every change (`PowerManager.ACTION_POWER_SAVE_MODE_CHANGED`). */
fun powerSaveModeFlow(context: Context): Flow<Boolean> = callbackFlow {
    val powerManager = context.getSystemService(PowerManager::class.java)
    val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            trySend(powerManager.isPowerSaveMode)
        }
    }
    val filter = IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
    } else {
        context.registerReceiver(receiver, filter)
    }
    trySend(powerManager.isPowerSaveMode)
    awaitClose { context.unregisterReceiver(receiver) }
}.distinctUntilChanged().conflate()

/** True while battery saver is on; reads again whenever the platform reports a change. */
@Composable
fun rememberPowerSaveMode(): State<Boolean> {
    val context = LocalContext.current
    val flow = remember(context) { powerSaveModeFlow(context) }
    return flow.collectAsState(initial = context.getSystemService(PowerManager::class.java).isPowerSaveMode)
}
