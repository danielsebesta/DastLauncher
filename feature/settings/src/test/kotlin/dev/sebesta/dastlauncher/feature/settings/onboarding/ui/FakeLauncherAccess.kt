package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessKind
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.LauncherAccess
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.RestrictedGuide

internal class FakeLauncherAccess(
    override val kinds: List<AccessKind> = AccessKind.entries,
    var held: Set<AccessKind> = emptySet(),
) : LauncherAccess {
    val switched = mutableListOf<Pair<AccessKind, Boolean>>()

    override fun guide(kind: AccessKind): RestrictedGuide = RestrictedGuide.NotNeeded

    override suspend fun granted(): Set<AccessKind> = held

    override suspend fun turnOn(kind: AccessKind) {
        switched += kind to true
    }

    override suspend fun turnOff(kind: AccessKind) {
        switched += kind to false
    }
}
