package dev.sebesta.dastlauncher.core.datastore.internal

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.datastore.readableData
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class DataStoreLauncherSettingsStore(
    private val store: DataStore<Preferences>,
) : LauncherSettingsStore {
    @Inject
    constructor(@ApplicationContext context: Context) : this(context.settingsStore)

    private val data = store.readableData()

    private val rulesKey = stringSetPreferencesKey("personal_notification_rules")

    override val notificationRules = data.map { it[rulesKey].orEmpty() }

    override suspend fun updateNotificationRules(transform: (Set<String>) -> Set<String>) {
        store.edit { preferences ->
            val next = transform(preferences[rulesKey].orEmpty())
            if (next.isEmpty()) preferences.remove(rulesKey) else preferences[rulesKey] = next
        }
    }

    override val iconPacks: Flow<List<String>> = data.map { preferences ->
        preferences[ICON_PACKS]?.split(PACK_SEPARATOR)?.filter { it.isNotBlank() } ?: emptyList()
    }

    override suspend fun setIconPacks(ordered: List<String>) {
        val cleaned = ordered.filter { it.isNotBlank() && PACK_SEPARATOR !in it }.distinct()
        store.edit { preferences ->
            if (cleaned.isEmpty()) {
                preferences.remove(ICON_PACKS)
            } else {
                preferences[ICON_PACKS] = cleaned.joinToString(PACK_SEPARATOR)
            }
        }
    }

    override val originalIcons: Flow<Boolean> = data.map { preferences ->
        preferences[ORIGINAL_ICONS] ?: false
    }

    override suspend fun setOriginalIcons(on: Boolean) {
        store.edit { preferences ->
            if (on) preferences[ORIGINAL_ICONS] = true else preferences.remove(ORIGINAL_ICONS)
        }
    }

    override val respectDoNotDisturb: Flow<Boolean> = data.map { preferences ->
        preferences[RESPECT_DO_NOT_DISTURB] ?: DEFAULT_RESPECT_DO_NOT_DISTURB
    }

    override suspend fun setRespectDoNotDisturb(respect: Boolean) {
        store.edit { preferences -> preferences[RESPECT_DO_NOT_DISTURB] = respect }
    }

    override val themeMode: Flow<ThemeMode> = data.map { preferences ->
        if (preferences.hasLegacyPureBlack()) {
            ThemeMode.Dark
        } else {
            ThemeMode.entries.firstOrNull { it.name == preferences[THEME_MODE] } ?: ThemeMode.System
        }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        store.edit { preferences ->
            preferences.splitLegacyPureBlack()
            if (mode == ThemeMode.System) preferences.remove(THEME_MODE) else preferences[THEME_MODE] = mode.name
        }
    }

    override val pitchBlack: Flow<Boolean> = data.map { preferences ->
        preferences[PITCH_BLACK] ?: preferences.hasLegacyPureBlack()
    }

    override suspend fun setPitchBlack(on: Boolean) {
        store.edit { preferences ->
            preferences.splitLegacyPureBlack()
            preferences[PITCH_BLACK] = on
        }
    }

    private fun Preferences.hasLegacyPureBlack(): Boolean = this[THEME_MODE] == LEGACY_PURE_BLACK

    private fun MutablePreferences.splitLegacyPureBlack() {
        if (!hasLegacyPureBlack()) return
        this[THEME_MODE] = ThemeMode.Dark.name
        this[PITCH_BLACK] = true
    }

    override val iconShape: Flow<String?> = data.map { preferences -> preferences[ICON_SHAPE] }

    override suspend fun setIconShape(key: String) {
        store.edit { preferences -> preferences[ICON_SHAPE] = key }
    }

    override val useSystemFont: Flow<Boolean> = data.map { preferences ->
        preferences[USE_SYSTEM_FONT] ?: false
    }

    override suspend fun setUseSystemFont(value: Boolean) {
        store.edit { preferences -> preferences[USE_SYSTEM_FONT] = value }
    }

    override val homeBlockOffsetDp: Flow<Int> = data.map { preferences ->
        (preferences[HOME_BLOCK_OFFSET] ?: LauncherSettingsStore.DEFAULT_HOME_BLOCK_OFFSET_DP)
            .coerceIn(LauncherSettingsStore.HOME_BLOCK_OFFSET_RANGE_DP)
    }

    override suspend fun setHomeBlockOffsetDp(offsetDp: Int) {
        val clamped = offsetDp.coerceIn(LauncherSettingsStore.HOME_BLOCK_OFFSET_RANGE_DP)
        store.edit { preferences ->
            if (clamped == LauncherSettingsStore.DEFAULT_HOME_BLOCK_OFFSET_DP) {
                preferences.remove(HOME_BLOCK_OFFSET)
            } else {
                preferences[HOME_BLOCK_OFFSET] = clamped
            }
        }
    }

    private companion object {
        val HOME_BLOCK_OFFSET = intPreferencesKey("home_block_offset_dp")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        const val LEGACY_PURE_BLACK = "PureBlack"
        val PITCH_BLACK = booleanPreferencesKey("pitch_black")
        val ICON_PACKS = stringPreferencesKey("icon_packs_ordered")
        val ORIGINAL_ICONS = booleanPreferencesKey("original_icons")
        val RESPECT_DO_NOT_DISTURB = booleanPreferencesKey("respect_do_not_disturb")
        const val DEFAULT_RESPECT_DO_NOT_DISTURB = true
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val USE_SYSTEM_FONT = booleanPreferencesKey("use_system_font")
        const val PACK_SEPARATOR = "\n"
    }
}
