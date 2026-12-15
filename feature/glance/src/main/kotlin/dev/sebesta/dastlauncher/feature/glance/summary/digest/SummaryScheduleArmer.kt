package dev.sebesta.dastlauncher.feature.glance.summary.digest

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Keeps the summary alarm in step with the stored schedule for as long as the process lives.
 *
 * The launcher is the home app, so its process starts at boot and an alarm armed here survives without a boot
 * receiver: every start arms the next time again, and the receiver arms the one after it. A change of the schedule,
 * including the defaults a reset restores, re-arms or cancels at once, and so does a change of the clock or the zone.
 */
class SummaryScheduleArmer @Inject internal constructor(
    private val settings: SettingsRepository,
    private val scheduler: SummaryScheduler,
    @ApplicationContext private val context: Context,
) {
    fun start(scope: CoroutineScope) {
        scope.launch {
            combine(settings.summarySchedule.distinctUntilChanged(), clockChanges()) { schedule, _ -> schedule }
                .collect { scheduler.arm(it) }
        }
    }

    private fun clockChanges(): Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
        awaitClose { context.unregisterReceiver(receiver) }
    }.onStart { emit(Unit) }
}
