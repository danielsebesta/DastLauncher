package dev.sebesta.dastlauncher.core.ui.nfc

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
fun rememberNfcSwitchedOn(): State<Boolean> {
    val context = LocalContext.current
    val switchedOn = remember(context) { mutableStateOf(isNfcSwitchedOn(context)) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context, intent: Intent) {
                switchedOn.value = isNfcSwitchedOn(context)
            }
        }
        context.registerReceiver(receiver, IntentFilter(NfcAdapter.ACTION_ADAPTER_STATE_CHANGED))
        switchedOn.value = isNfcSwitchedOn(context)
        onDispose { context.unregisterReceiver(receiver) }
    }
    return switchedOn
}

private fun isNfcSwitchedOn(context: Context): Boolean = NfcAdapter.getDefaultAdapter(context)?.isEnabled == true
