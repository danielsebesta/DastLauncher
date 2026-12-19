package dev.sebesta.dastlauncher.feature.home.modes

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ModeBoundaryReceiver : BroadcastReceiver() {
    @Inject
    lateinit var controller: ModeLifecycleController

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ModeBoundaryAlarm.ACTION) return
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
