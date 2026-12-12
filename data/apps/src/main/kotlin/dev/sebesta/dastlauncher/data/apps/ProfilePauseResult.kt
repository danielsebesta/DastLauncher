package dev.sebesta.dastlauncher.data.apps

enum class ProfilePauseResult {
    /** The system took the request; [AppIndexRepository.index] changes when it confirms, possibly after asking the
     * user for the profile's credential. */
    Requested,

    /** Only the foreground home app may pause a profile. */
    NotHomeApp,
    Failed,
}
