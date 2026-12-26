package dev.sebesta.dastlauncher.feature.glance.weather

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.WeatherSnapshot

@Immutable
data class WeatherSettingsState(
    val enabled: Boolean = false,
    val providerPackage: String? = null,
    val hasToken: Boolean = false,
    val unit: WeatherUnit = WeatherUnit.Auto,
    val snapshot: WeatherSnapshot? = null,
    val lastProvider: String? = null,
) {
    fun shownSnapshot(nowEpochMs: Long): WeatherSnapshot? =
        snapshot?.takeIf { enabled && it.isFresh(nowEpochMs) }

    fun isStale(nowEpochMs: Long): Boolean =
        enabled && snapshot != null && snapshot.isFresh(nowEpochMs).not()

    override fun toString(): String =
        "WeatherSettingsState(enabled=$enabled, providerPackage=$providerPackage, " +
            "hasToken=$hasToken, unit=$unit, snapshot=${snapshot != null}, lastProvider=$lastProvider)"
}
