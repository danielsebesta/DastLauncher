package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.data.notifications.InstallSource

internal class FakeInstallSource(private val outsideStore: Boolean = false) : InstallSource {
    override fun isOutsideStore(): Boolean = outsideStore
}
