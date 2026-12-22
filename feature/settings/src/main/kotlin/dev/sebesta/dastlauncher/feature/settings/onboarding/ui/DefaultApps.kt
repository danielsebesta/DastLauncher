package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

internal interface DefaultApps {
    suspend fun forEssentials(): List<List<DefaultApp>>
}
