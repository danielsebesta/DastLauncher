package dev.sebesta.dastlauncher.core.model

/*
 * App locking and quick-hide (eight-proposals batch e): pure launch decisions
 * for biometric-locked apps and a gesture-hidden set.
 *
 * Honest scope, also stated in the PR: this protects against curious eyes on
 * an unlocked phone. It is not a vault — the apps and their data stay exactly
 * as Android keeps them, and anyone with the device credential can remove
 * the lock. No Accessibility service is involved anywhere in this design;
 * the Android layer asks BiometricPrompt before starting the activity and
 * simply does not start it on failure.
 *
 * Privacy contract: Private Space entries are never stored here (the system
 * already locks that profile), package names never print through toString,
 * and a locked or hidden entry is excluded from backup export by
 * [AppLockPolicy.backupEligible] unless the caller explicitly opts in —
 * a backup must not become a list of what the user hides.
 */

/** What launching one entry requires right now. */
enum class LaunchGate {
    Allow,
    RequireBiometric,
    Hidden,
}

data class AppLockPolicy(
    val locked: Set<ModeEntry> = emptySet(),
    val quickHidden: Set<ModeEntry> = emptySet(),
    /** Seconds a successful unlock stays valid for the same entry. */
    val graceSeconds: Int = DEFAULT_GRACE_SECONDS,
    val relockOnScreenOff: Boolean = true,
) {
    init {
        require(graceSeconds in 0..MAX_GRACE_SECONDS) { "graceSeconds out of range" }
    }

    /** The form safe to store: private entries dropped, caps applied. */
    fun sanitised(): AppLockPolicy = copy(
        locked = locked.sanitisedEntries(),
        quickHidden = quickHidden.sanitisedEntries(),
    )

    /**
     * Entries allowed into the user's own backup. Empty unless the user
     * explicitly opted in to backing up which apps they lock or hide.
     */
    fun backupEligible(includeSensitive: Boolean): AppLockPolicy =
        if (includeSensitive) sanitised() else AppLockPolicy(graceSeconds = graceSeconds)

    override fun toString(): String =
        "AppLockPolicy(locked=${locked.size}, quickHidden=${quickHidden.size}, graceSeconds=$graceSeconds)"

    private fun Set<ModeEntry>.sanitisedEntries(): Set<ModeEntry> =
        filter { it.profileKind != ProfileKind.Private }
            .filter { it.packageName.isNotBlank() && it.activityName.isNotBlank() }
            .take(MAX_ENTRIES)
            .toSet()

    companion object {
        const val DEFAULT_GRACE_SECONDS: Int = 60
        const val MAX_GRACE_SECONDS: Int = 15 * 60
        const val MAX_ENTRIES: Int = 256
    }
}

/**
 * Tracks the last successful unlock per entry on a monotonic clock supplied
 * by the caller. No polling: expiry is evaluated when a launch is asked for.
 */
class AppLockSession(
    private val policy: AppLockPolicy,
) {
    private val unlockedAtSeconds = mutableMapOf<ModeEntry, Long>()
    private var quickHideActive: Boolean = false

    fun setQuickHideActive(active: Boolean) {
        quickHideActive = active
    }

    fun isQuickHideActive(): Boolean = quickHideActive

    fun recordUnlock(entry: ModeEntry, monotonicSeconds: Long) {
        unlockedAtSeconds[entry] = monotonicSeconds
    }

    /** Screen-off relocks everything when the policy asks for it. */
    fun onScreenOff() {
        if (policy.relockOnScreenOff) unlockedAtSeconds.clear()
    }

    fun gateFor(entry: ModeEntry, monotonicSeconds: Long): LaunchGate {
        if (quickHideActive && entry in policy.quickHidden) return LaunchGate.Hidden
        if (entry !in policy.locked) return LaunchGate.Allow
        val unlockedAt = unlockedAtSeconds[entry] ?: return LaunchGate.RequireBiometric
        val elapsed = monotonicSeconds - unlockedAt
        return if (elapsed in 0..policy.graceSeconds) {
            LaunchGate.Allow
        } else {
            LaunchGate.RequireBiometric
        }
    }
}
