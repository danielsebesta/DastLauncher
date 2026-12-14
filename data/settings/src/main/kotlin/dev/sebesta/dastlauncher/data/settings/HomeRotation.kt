package dev.sebesta.dastlauncher.data.settings

/**
 * How the home activity is allowed to rotate (parity T6). [FollowSystem] leaves the orientation to the system,
 * including its rotation lock; [PortraitOnly] keeps home upright on phones held sideways.
 */
enum class HomeRotation {
    FollowSystem,
    PortraitOnly,
}
