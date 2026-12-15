package dev.sebesta.dastlauncher.feature.settings

/** The Android API level the Private space rows gate on (app index spec rules 48 and 54). */
internal fun interface DeviceSdk {
    fun sdkInt(): Int
}
