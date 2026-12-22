package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

internal class FakeDefaultApps(
    private val defaults: List<List<DefaultApp>> = emptyList(),
) : DefaultApps {
    override suspend fun forEssentials(): List<List<DefaultApp>> = defaults
}
