package dev.sebesta.dastlauncher.core.model

enum class LaunchGate {
    Allow,
    RequireBiometric,
    Hidden,
}

data class AppLockPolicy(
    val locked: Set<ModeEntry> = emptySet(),
    val quickHidden: Set<ModeEntry> = emptySet(),
    val graceSeconds: Int = DEFAULT_GRACE_SECONDS,
    val relockOnScreenOff: Boolean = true,
) {
    init {
        require(graceSeconds in 0..MAX_GRACE_SECONDS) { "graceSeconds out of range" }
    }

    fun sanitised(): AppLockPolicy = copy(
        locked = locked.sanitisedEntries(),
        quickHidden = quickHidden.sanitisedEntries(),
    )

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
