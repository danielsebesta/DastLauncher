package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.feature.settings.LockServiceStatus

/** The lock service's state, switched by the test. */
class FakeLockServiceStatus(var enabled: Boolean = false) : LockServiceStatus {
    override fun isEnabled(): Boolean = enabled
}
