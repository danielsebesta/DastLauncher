package dev.sebesta.dastlauncher.feature.home.gesture

/** The lock service behind [ScreenLocker], so home never reaches past the one interface. */
internal class AndroidScreenLocker : ScreenLocker {
    override fun lock(): Boolean = LockAccessibilityService.lock()
}
