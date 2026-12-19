package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.feature.settings.LockServiceStatus

class FakeLockServiceStatus(var enabled: Boolean = false) : LockServiceStatus {
    override fun isEnabled(): Boolean = enabled
}
