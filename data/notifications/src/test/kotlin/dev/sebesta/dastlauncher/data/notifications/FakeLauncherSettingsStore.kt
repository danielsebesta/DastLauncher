package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeLauncherSettingsStore : LauncherSettingsStore {
    override val iconPacks = MutableStateFlow<List<String>>(emptyList())
    override val originalIcons = MutableStateFlow(false)
    override val notificationRules = MutableStateFlow<Set<String>>(emptySet())
    override val respectDoNotDisturb = MutableStateFlow(true)
    override val themeMode = MutableStateFlow(ThemeMode.System)
    override val pitchBlack = MutableStateFlow(false)
    override val iconShape = MutableStateFlow<String?>(null)
    override val useSystemFont = MutableStateFlow(false)
    override val homeBlockOffsetDp = MutableStateFlow(LauncherSettingsStore.DEFAULT_HOME_BLOCK_OFFSET_DP)

    override suspend fun setIconPacks(ordered: List<String>) {
        iconPacks.value = ordered.distinct()
    }

    override suspend fun setOriginalIcons(on: Boolean) {
        originalIcons.value = on
    }

    override suspend fun updateNotificationRules(transform: (Set<String>) -> Set<String>) {
        notificationRules.value = transform(notificationRules.value)
    }

    override suspend fun setRespectDoNotDisturb(respect: Boolean) {
        respectDoNotDisturb.value = respect
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        themeMode.value = mode
    }

    override suspend fun setPitchBlack(on: Boolean) {
        pitchBlack.value = on
    }

    override suspend fun setIconShape(key: String) {
        iconShape.value = key
    }

    override suspend fun setUseSystemFont(value: Boolean) {
        useSystemFont.value = value
    }

    override suspend fun setHomeBlockOffsetDp(offsetDp: Int) {
        homeBlockOffsetDp.value = offsetDp
    }
}
