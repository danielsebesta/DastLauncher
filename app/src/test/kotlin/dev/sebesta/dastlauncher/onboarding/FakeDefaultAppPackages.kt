package dev.sebesta.dastlauncher.onboarding

/** The system defaults a test picks: phone, messages, camera, browser packages, null where there is none. */
internal class FakeDefaultAppPackages(
    private val defaults: List<String?> = emptyList(),
) : DefaultAppPackages {
    override fun packages(): List<String?> = defaults
}
