package dev.sebesta.dastlauncher.data.usage

import android.content.Intent

/**
 * What the app sheet's Screen time row reads (parity P8). The system's usage stats need the user-granted usage
 * access — an appop granted in system settings, not a runtime permission — and the per-app screen-time screen is
 * whatever activity on this device resolves `Settings.ACTION_APP_USAGE_SETTINGS`.
 */
interface ScreenTime {
    /** True when the user granted usage access to DastLauncher in system settings. */
    fun hasUsageAccess(): Boolean

    /**
     * The package's foreground minutes today from the system's usage stats, or null while usage access is not
     * granted or the read fails. Reads the system synchronously, so callers use it off the main thread.
     */
    fun todayMinutes(packageName: String): Int?

    /**
     * The system's per-app screen-time screen for [packageName], or null when no activity on this device
     * resolves it, so the caller can hide the row.
     */
    fun screenTimeScreen(packageName: String): Intent?

    /** The system's usage-access settings page, where the user grants the access. */
    fun usageAccessSettings(): Intent
}
