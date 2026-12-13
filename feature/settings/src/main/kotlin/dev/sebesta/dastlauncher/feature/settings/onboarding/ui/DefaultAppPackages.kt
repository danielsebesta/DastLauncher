package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

/**
 * The packages the system resolved as the user's phone, messages, camera and browser apps, in that order.
 *
 * An entry is null when the system named no default for that job, so the picker can fall back to the well-known
 * packages it still finds on the phone. Positions are the contract: index 0 is the dialer, 1 messages, 2 camera
 * and 3 the browser.
 */
internal interface DefaultAppPackages {
    fun packages(): List<String?>
}
