package dev.sebesta.dastlauncher.data.apps

internal sealed interface PlatformEvent {
    /** The callbacks are registered; anything that changed before is unknown. */
    data object Listening : PlatformEvent

    /** A profile was added, removed, paused, resumed, locked, unlocked or reconfigured. */
    data object ProfilesChanged : PlatformEvent

    data object LocaleChanged : PlatformEvent

    /**
     * A profile went unavailable or inaccessible: its quiet mode was turned on, or the private space stopped. The
     * broadcast names the profile in an extra, which is [profileSerial] unless it could not be read.
     *
     * The data of that profile must go at once, without waiting for a snapshot (app index spec rule 64).
     */
    data class ProfileUnavailable(val profileSerial: Long?) : PlatformEvent

    /**
     * Something about these packages changed in a profile: added, removed, updated, enabled, disabled, suspended,
     * unsuspended, or their storage came or went. The index reads them again rather than trusting the kind of event,
     * so events applied late or out of order still end in the system's current state.
     */
    data class PackagesChanged(val profileSerial: Long, val packageNames: List<String>) : PlatformEvent

    data class LoadingProgressChanged(
        val profileSerial: Long,
        val packageName: String,
        val progress: Float,
    ) : PlatformEvent
}
