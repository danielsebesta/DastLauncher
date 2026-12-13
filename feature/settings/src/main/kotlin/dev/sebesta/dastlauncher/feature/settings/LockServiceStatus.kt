package dev.sebesta.dastlauncher.feature.settings

/**
 * Whether the user has allowed the lock service in the system accessibility settings. The service itself
 * lives in `feature/home` (the module that runs bindings), which settings must not depend on, so the class
 * name is spelled once here and must match the declaration in the app manifest.
 */
internal interface LockServiceStatus {
    fun isEnabled(): Boolean
}

/** The lock service's class, as declared in the app manifest; it is never enabled by default. */
internal const val LOCK_SERVICE_CLASS_NAME: String =
    "dev.sebesta.dastlauncher.feature.home.gesture.LockAccessibilityService"
