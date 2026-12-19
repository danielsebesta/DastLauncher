package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

internal class FakeDefaultAppPackages(
    private val defaults: List<String?> = emptyList(),
) : DefaultAppPackages {
    override fun packages(): List<String?> = defaults
}
