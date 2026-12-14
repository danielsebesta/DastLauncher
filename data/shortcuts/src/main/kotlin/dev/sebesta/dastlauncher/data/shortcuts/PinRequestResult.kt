package dev.sebesta.dastlauncher.data.shortcuts

/** The outcome of asking the system to pin one shortcut to the home screen. */
enum class PinRequestResult {
    /** The pin request was sent and accepted; the system pins the shortcut. */
    Requested,

    /** The current default launcher cannot be asked to pin shortcuts on this device. */
    NotSupported,

    /** DastLauncher does not hold the home role, so nothing can be pinned. */
    NotHost,

    /** The app is gone, its profile is locked, or the shortcut no longer exists. */
    Gone,
}
