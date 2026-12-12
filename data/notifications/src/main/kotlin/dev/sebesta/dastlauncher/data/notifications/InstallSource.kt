package dev.sebesta.dastlauncher.data.notifications

/**
 * Where this copy of DastLauncher came from, as far as Android's restricted settings are concerned
 * (settings spec rule 21).
 */
interface InstallSource {
    /**
     * True when the app was installed from a local or downloaded file, so Android 13+ may block notification access
     * behind "Allow restricted settings" until the user lifts it in App info.
     */
    fun isOutsideStore(): Boolean
}
