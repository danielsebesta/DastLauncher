package dev.sebesta.dastlauncher.feature.widgets.bind

import android.os.UserHandle
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class WidgetProviderLookup @Inject constructor(
    private val manager: WidgetManagerGateway,
    private val profiles: WidgetProfiles,
) {
    fun find(placement: WidgetPlacement): InstalledProvider? {
        val profile = profileOf(placement) ?: return null
        val info = runCatching { manager.getInstalledProvidersForProfile(profile) }
            .getOrDefault(emptyList())
            .firstOrNull { candidate ->
                candidate.provider.packageName == placement.provider.packageName &&
                    candidate.provider.className == placement.provider.className
            }
        return info?.let { InstalledProvider(profile, it) }
    }

    private fun profileOf(placement: WidgetPlacement): UserHandle? {
        val sameKind = profiles.hostable().filter { profiles.kindOf(it) == placement.profileKind }
        return sameKind.firstOrNull { profiles.serialOf(it) == placement.profileSerial } ?: sameKind.firstOrNull()
    }
}
