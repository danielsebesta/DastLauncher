package dev.sebesta.dastlauncher.core.datastore.internal

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class DataStoreLauncherSettingsStore(
    private val store: DataStore<Preferences>,
) : LauncherSettingsStore {
    @Inject
    constructor(@ApplicationContext context: Context) : this(context.settingsStore)

    override val iconPacks: Flow<List<String>> = store.data.map { preferences ->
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

    override val materialSymbolsDefault: Flow<Boolean> = store.data.map { preferences ->
        preferences[MATERIAL_SYMBOLS_DEFAULT] ?: false
    }

    override suspend fun setMaterialSymbolsDefault(enabled: Boolean) {
        store.edit { preferences ->
            if (enabled) preferences[MATERIAL_SYMBOLS_DEFAULT] = true else preferences.remove(MATERIAL_SYMBOLS_DEFAULT)
        }
    }

    override val unknownAppIconFallbackKey: Flow<String> = store.data.map { preferences ->
        preferences[UNKNOWN_APP_ICON_FALLBACK] ?: DEFAULT_UNKNOWN_APP_ICON_FALLBACK
    }

    override suspend fun setUnknownAppIconFallbackKey(key: String) {
        store.edit { preferences ->
            if (key == DEFAULT_UNKNOWN_APP_ICON_FALLBACK) {
                preferences.remove(UNKNOWN_APP_ICON_FALLBACK)
            } else {
                preferences[UNKNOWN_APP_ICON_FALLBACK] = key
            }
        }
    }

    override val respectDoNotDisturb: Flow<Boolean> = store.data.map { preferences ->
        preferences[RESPECT_DO_NOT_DISTURB] ?: DEFAULT_RESPECT_DO_NOT_DISTURB
    }

    override suspend fun setRespectDoNotDisturb(respect: Boolean) {
        store.edit { preferences -> preferences[RESPECT_DO_NOT_DISTURB] = respect }
    }

    override val themeMode: Flow<ThemeMode> = store.data.map { preferences ->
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

    override val pitchBlack: Flow<Boolean> = store.data.map { preferences ->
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

    override val iconShape: Flow<String?> = store.data.map { preferences -> preferences[ICON_SHAPE] }

    override suspend fun setIconShape(key: String) {
        store.edit { preferences -> preferences[ICON_SHAPE] = key }
    }

    override val useSystemFont: Flow<Boolean> = store.data.map { preferences ->
        preferences[USE_SYSTEM_FONT] ?: false
    }

    override suspend fun setUseSystemFont(value: Boolean) {
        store.edit { preferences -> preferences[USE_SYSTEM_FONT] = value }
    }

    override val homeBlockOffsetDp: Flow<Int> = store.data.map { preferences ->
        (preferences[HOME_BLOCK_OFFSET] ?: 0).coerceIn(LauncherSettingsStore.HOME_BLOCK_OFFSET_RANGE_DP)
    }

    override suspend fun setHomeBlockOffsetDp(offsetDp: Int) {
        val clamped = offsetDp.coerceIn(LauncherSettingsStore.HOME_BLOCK_OFFSET_RANGE_DP)
        store.edit { preferences ->
            if (clamped == 0) preferences.remove(HOME_BLOCK_OFFSET) else preferences[HOME_BLOCK_OFFSET] = clamped
        }
    }

    private companion object {
        val HOME_BLOCK_OFFSET = intPreferencesKey("home_block_offset_dp")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        const val LEGACY_PURE_BLACK = "PureBlack"
        val PITCH_BLACK = booleanPreferencesKey("pitch_black")
        val ICON_PACKS = stringPreferencesKey("icon_packs_ordered")
        val MATERIAL_SYMBOLS_DEFAULT = booleanPreferencesKey("material_symbols_default")
        val UNKNOWN_APP_ICON_FALLBACK = stringPreferencesKey("unknown_app_icon_fallback")
        const val DEFAULT_UNKNOWN_APP_ICON_FALLBACK = "app_icon"
        val RESPECT_DO_NOT_DISTURB = booleanPreferencesKey("respect_do_not_disturb")
        const val DEFAULT_RESPECT_DO_NOT_DISTURB = true
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val USE_SYSTEM_FONT = booleanPreferencesKey("use_system_font")
        const val PACK_SEPARATOR = "\n"
    }
}
