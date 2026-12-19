package dev.sebesta.dastlauncher.feature.home.gesture

internal class AndroidScreenLocker : ScreenLocker {
    override fun lock(): Boolean = LockAccessibilityService.lock()
}
