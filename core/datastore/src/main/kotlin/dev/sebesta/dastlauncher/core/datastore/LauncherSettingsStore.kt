package dev.sebesta.dastlauncher.core.datastore

import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface LauncherSettingsStore {
    val iconPacks: Flow<List<String>>

    suspend fun setIconPacks(ordered: List<String>)

    val originalIcons: Flow<Boolean> get() = flowOf(false)

    suspend fun setOriginalIcons(on: Boolean) = Unit

    val notificationRules: Flow<Set<String>> get() = flowOf(emptySet())

    suspend fun updateNotificationRules(transform: (Set<String>) -> Set<String>) = Unit

    val respectDoNotDisturb: Flow<Boolean>

    suspend fun setRespectDoNotDisturb(respect: Boolean)

    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)

    val pitchBlack: Flow<Boolean> get() = flowOf(false)

    suspend fun setPitchBlack(on: Boolean) = Unit

    val iconShape: Flow<String?>

    suspend fun setIconShape(key: String)

    val useSystemFont: Flow<Boolean>

    suspend fun setUseSystemFont(value: Boolean)

    val homeBlockOffsetDp: Flow<Int> get() = flowOf(DEFAULT_HOME_BLOCK_OFFSET_DP)

    suspend fun setHomeBlockOffsetDp(offsetDp: Int) = Unit

    companion object {
        const val DEFAULT_HOME_BLOCK_OFFSET_DP = 80
        val HOME_BLOCK_OFFSET_RANGE_DP = -32..600
    }
}
