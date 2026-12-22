package dev.sebesta.dastlauncher.feature.settings.onboarding.wizard

internal interface LauncherAccess {
    val kinds: List<AccessKind>

    fun guide(kind: AccessKind): RestrictedGuide

    suspend fun granted(): Set<AccessKind>

    suspend fun turnOn(kind: AccessKind)

    suspend fun turnOff(kind: AccessKind)
}
