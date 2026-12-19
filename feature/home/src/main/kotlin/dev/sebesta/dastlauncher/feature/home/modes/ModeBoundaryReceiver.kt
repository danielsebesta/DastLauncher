package dev.sebesta.dastlauncher.feature.home.modes

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/*
 * Receives the single inexact mode-boundary alarm.
 *
 * Declared exported=false in the feature/home manifest: the only sender is
 * our own AlarmManager PendingIntent, which AlarmManager delivers with our
 * identity, so no other app can spoof a boundary and no intent extra is
 * ever trusted (there are none). The action is checked anyway, so a stray
 * delivery does nothing.
 *
 * There is deliberately no BOOT_COMPLETED receiver: alarms do not survive
 * a reboot, but nothing needs them to. The active mode is always derived
 * from the persisted pin, the schedule and the clock, so the first home
 * start after boot re-evaluates and re-arms the alarm; a boundary that
 * passed while the phone was off has no visible effect to catch up, the
 * NFC activation must not resurrect, and the wallpaper capture is gone
 * either way. RECEIVE_BOOT_COMPLETED plus an exported receiver would buy
 * nothing and widen the surface.
 */
@AndroidEntryPoint
class ModeBoundaryReceiver : BroadcastReceiver() {
    @Inject
    lateinit var controller: ModeLifecycleController

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ModeBoundaryAlarm.ACTION) return
        // Hold the process only until the snapshot is loaded, the boundary
        // evaluated and the next alarm armed (see handleBoundaryFired).
        val pending = goAsync()
        CoroutineScope(Dispatchers.Main.immediate).launch {
            try {
                controller.handleBoundaryFired()
            } finally {
                pending.finish()
            }
        }
    }
}
