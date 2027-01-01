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
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@AndroidEntryPoint
class WeatherUpdateReceiver : BroadcastReceiver() {
    @Inject
    internal lateinit var preferences: WeatherPreferences

    @Inject
    internal lateinit var glancePreferences: GlancePreferences

    override fun onReceive(context: Context, intent: Intent) {
        val accept = when (intent.action) {
            WeatherProtocol.ACTION -> ownUpdate(intent)
            WeatherGadgetbridge.ACTION -> gadgetbridgeUpdate(intent)
            else -> return
        }
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                withTimeoutOrNull(LoadingTimeout) {
                    preferences.awaitLoaded()
                    glancePreferences.awaitLoaded()
                } ?: return@launch
                accept()?.let { preferences.cache(it.snapshot, it.providerPackage) }
            } finally {
                pending.finish()
            }
        }
    }

    private fun ownUpdate(intent: Intent): () -> AcceptedWeather? {
        val json = intent.getStringExtra(WeatherProtocol.EXTRA_JSON)
        val token = intent.getStringExtra(WeatherProtocol.EXTRA_TOKEN)
        return {
            WeatherGate.accept(
                json = json,
                providedToken = token,
                state = settingsState(),
                expectedToken = preferences.token,
                nowEpochMs = System.currentTimeMillis(),
            )
        }
    }

    private fun gadgetbridgeUpdate(intent: Intent): () -> AcceptedWeather? {
        val incoming = WeatherGadgetbridge.read(intent)
        return {
            incoming?.let {
                WeatherGate.acceptShared(
                    payload = it.payload,
                    payloadBytes = it.payloadBytes,
                    providedToken = null,
                    state = settingsState(),
                    expectedToken = preferences.token,
                    nowEpochMs = System.currentTimeMillis(),
                )
            }
        }
    }

    private fun settingsState() = preferences.state.copy(enabled = glancePreferences.weather)

    private companion object {
        val LoadingTimeout = 5.seconds
    }
}
