package dev.sebesta.dastlauncher.core.datastore.internal

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DataStoreLauncherSettingsStoreTest {
    private class FakeStore : DataStore<Preferences> {
        private val state = MutableStateFlow<Preferences>(emptyPreferences())
        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
            val next = transform(state.value)
            state.value = next
            return next
        }

        fun raw(): Preferences = state.value
    }

    @Test
    fun `an empty store reads as every default`() = runTest {
        val store = DataStoreLauncherSettingsStore(FakeStore())

        assertEquals(emptyList<String>(), store.iconPacks.first())
        assertFalse(store.originalIcons.first())
        assertTrue(store.respectDoNotDisturb.first())
        assertEquals(ThemeMode.System, store.themeMode.first())
        assertNull(store.iconShape.first())
        assertFalse(store.useSystemFont.first())
        assertEquals(80, store.homeBlockOffsetDp.first())
    }

    @Test
    fun `icon packs keep their order and drop repeats blanks and newlines`() = runTest {
        val fake = FakeStore()
        val store = DataStoreLauncherSettingsStore(fake)

        store.setIconPacks(listOf("pack.b", "", "pack.a", "pack.b", "  ", "bad\npack"))

        assertEquals(listOf("pack.b", "pack.a"), store.iconPacks.first())
        assertEquals("pack.b\npack.a", fake.raw()[stringPreferencesKey("icon_packs_ordered")])
    }

    @Test
    fun `clearing the icon packs removes the stored value`() = runTest {
        val fake = FakeStore()
        val store = DataStoreLauncherSettingsStore(fake)
        store.setIconPacks(listOf("pack.a"))

        store.setIconPacks(emptyList())

        assertEquals(emptyList<String>(), store.iconPacks.first())
        assertNull(fake.raw()[stringPreferencesKey("icon_packs_ordered")])
    }

    @Test
    fun `a planted icon pack value skips its blank lines`() = runTest {
        val fake = FakeStore()
        fake.edit {
            it[stringPreferencesKey("icon_packs_ordered")] =
                listOf("", "pack.a", "", "pack.b", "").joinToString("\n")
        }
        val store = DataStoreLauncherSettingsStore(fake)

        assertEquals(listOf("pack.a", "pack.b"), store.iconPacks.first())
    }

    @Test
    fun `original icons are stored only while on`() = runTest {
        val fake = FakeStore()
        val store = DataStoreLauncherSettingsStore(fake)

        store.setOriginalIcons(true)
        assertTrue(store.originalIcons.first())

        store.setOriginalIcons(false)
        assertFalse(store.originalIcons.first())
        assertTrue(fake.raw().asMap().isEmpty())
    }

    @Test
    fun `an icon style that is gone reads as the wallpaper colours`() = runTest {
        val fake = FakeStore()
        fake.edit {
            it[booleanPreferencesKey("material_symbols_default")] = true
            it[stringPreferencesKey("unknown_app_icon_fallback")] = "ring"
        }

        assertFalse(DataStoreLauncherSettingsStore(fake).originalIcons.first())
    }

    @Test
    fun `respecting do not disturb can be turned off and back on`() = runTest {
        val store = DataStoreLauncherSettingsStore(FakeStore())

        store.setRespectDoNotDisturb(false)
        assertFalse(store.respectDoNotDisturb.first())

        store.setRespectDoNotDisturb(true)
        assertTrue(store.respectDoNotDisturb.first())
    }

    @Test
    fun `theme mode is stored by name and system removes it`() = runTest {
        val fake = FakeStore()
        val store = DataStoreLauncherSettingsStore(fake)

        store.setThemeMode(ThemeMode.Dark)
        assertEquals(ThemeMode.Dark, store.themeMode.first())
        assertEquals("Dark", fake.raw()[stringPreferencesKey("theme_mode")])

        store.setThemeMode(ThemeMode.System)
        assertEquals(ThemeMode.System, store.themeMode.first())
        assertNull(fake.raw()[stringPreferencesKey("theme_mode")])
    }

    @Test
    fun `the pure black theme of earlier versions reads as dark with black surfaces`() = runTest {
        val fake = FakeStore()
        fake.edit { it[stringPreferencesKey("theme_mode")] = "PureBlack" }
        val store = DataStoreLauncherSettingsStore(fake)

        assertEquals(ThemeMode.Dark, store.themeMode.first())
        assertEquals(true, store.pitchBlack.first())

        store.setThemeMode(ThemeMode.System)
        assertEquals(ThemeMode.System, store.themeMode.first())
        assertEquals(true, store.pitchBlack.first())
    }

    @Test
    fun `turning black surfaces off after an upgrade keeps the dark theme`() = runTest {
        val fake = FakeStore()
        fake.edit { it[stringPreferencesKey("theme_mode")] = "PureBlack" }
        val store = DataStoreLauncherSettingsStore(fake)

        store.setPitchBlack(false)

        assertEquals(ThemeMode.Dark, store.themeMode.first())
        assertEquals(false, store.pitchBlack.first())
    }

    @Test
    fun `an unknown stored theme name reads as system`() = runTest {
        val fake = FakeStore()
        fake.edit { it[stringPreferencesKey("theme_mode")] = "Neon" }
        val store = DataStoreLauncherSettingsStore(fake)

        assertEquals(ThemeMode.System, store.themeMode.first())
    }

    @Test
    fun `the icon shape key round trips`() = runTest {
        val store = DataStoreLauncherSettingsStore(FakeStore())

        store.setIconShape("squircle")

        assertEquals("squircle", store.iconShape.first())
    }

    @Test
    fun `the system font choice round trips`() = runTest {
        val store = DataStoreLauncherSettingsStore(FakeStore())

        store.setUseSystemFont(true)

        assertTrue(store.useSystemFont.first())
    }

    @Test
    fun `the home block offset is clamped on write and only the default removes it`() = runTest {
        val fake = FakeStore()
        val store = DataStoreLauncherSettingsStore(fake)

        store.setHomeBlockOffsetDp(10_000)
        assertEquals(600, store.homeBlockOffsetDp.first())

        store.setHomeBlockOffsetDp(-10_000)
        assertEquals(-32, store.homeBlockOffsetDp.first())

        store.setHomeBlockOffsetDp(0)
        assertEquals(0, store.homeBlockOffsetDp.first())
        assertEquals(0, fake.raw()[intPreferencesKey("home_block_offset_dp")])

        store.setHomeBlockOffsetDp(80)
        assertEquals(80, store.homeBlockOffsetDp.first())
        assertNull(fake.raw()[intPreferencesKey("home_block_offset_dp")])
    }

    @Test
    fun `a planted out of range home block offset is clamped on read`() = runTest {
        val fake = FakeStore()
        fake.edit { it[intPreferencesKey("home_block_offset_dp")] = 10_000 }
        val store = DataStoreLauncherSettingsStore(fake)

        assertEquals(600, store.homeBlockOffsetDp.first())
    }
}
