package dev.sebesta.dastlauncher.feature.home.gesture

/** The one lock operation a bound gesture may ask for; false when the lock service is off. */
internal interface ScreenLocker {
    fun lock(): Boolean
}
