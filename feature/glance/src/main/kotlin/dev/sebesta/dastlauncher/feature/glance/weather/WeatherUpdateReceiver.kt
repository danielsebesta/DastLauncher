package dev.sebesta.dastlauncher.feature.glance.weather

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import dev.sebesta.dastlauncher.feature.glance.GlancePreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class WeatherUpdateReceiver : BroadcastReceiver() {
    @Inject
    internal lateinit var preferences: WeatherPreferences

    @Inject
    internal lateinit var glancePreferences: GlancePreferences

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != WeatherProtocol.ACTION) return
        val json = intent.getStringExtra(WeatherProtocol.EXTRA_JSON)
        val token = intent.getStringExtra(WeatherProtocol.EXTRA_TOKEN)
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                preferences.awaitLoaded()
                glancePreferences.awaitLoaded()
                val accepted = WeatherGate.accept(
                    json = json,
                    providedToken = token,
                    state = preferences.state.copy(enabled = glancePreferences.weather),
                    expectedToken = preferences.token,
                    nowEpochMs = System.currentTimeMillis(),
                )
                if (accepted != null) preferences.cache(accepted.snapshot, accepted.providerPackage)
            } finally {
                pending.finish()
            }
        }
    }
}
