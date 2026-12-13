package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

/** The system defaults a test picks: phone, messages, camera, browser packages, null where there is none. */
internal class FakeDefaultAppPackages(
    private val defaults: List<String?> = emptyList(),
) : DefaultAppPackages {
    override fun packages(): List<String?> = defaults
}
