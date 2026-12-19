package dev.sebesta.dastlauncher.feature.glance

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

internal fun interruptionFilterMeansDoNotDisturbOn(filter: Int): Boolean =
    filter != NotificationManager.INTERRUPTION_FILTER_ALL

internal class PlatformDoNotDisturbSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : DoNotDisturbSource {
    private val notificationManager = context.getSystemService(NotificationManager::class.java)

    override val doNotDisturbOn: Flow<Boolean> = callbackFlow {
        fun emitCurrent() {
            val filter = runCatching { notificationManager.currentInterruptionFilter }
                .getOrDefault(NotificationManager.INTERRUPTION_FILTER_ALL)
            trySend(interruptionFilterMeansDoNotDisturbOn(filter))
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = emitCurrent()
        }
        val actions = IntentFilter(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED)
        ContextCompat.registerReceiver(context, receiver, actions, ContextCompat.RECEIVER_NOT_EXPORTED)
        emitCurrent()
        awaitClose { runCatching { context.unregisterReceiver(receiver) } }
    }.distinctUntilChanged()
}
