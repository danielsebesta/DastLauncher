package dev.sebesta.dastlauncher.core.datastore

import android.app.Application
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.datastore.internal.DataStoreLauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DataStoreLauncherSettingsStoreTest {
    // Each test needs its own file: one DataStore file may have only one DataStore in a process.
    private val file = File(cacheDir(), "test-launcher-settings-${UUID.randomUUID()}.preferences_pb")
    private val preferences = PreferenceDataStoreFactory.create { file }
    private val store = DataStoreLauncherSettingsStore(preferences)

    @After
    fun tearDown() {
        file.delete()
    }

    @Test
    fun `a fresh install starts with no icon packs`() = runBlocking {
        assertEquals(emptyList<String>(), store.iconPacks.first())
    }

    @Test
    fun `writing the pack order keeps it in order and drops repeats`() = runBlocking {
        store.setIconPacks(listOf("pack.two", "pack.one", "pack.two"))

        assertEquals(listOf("pack.two", "pack.one"), store.iconPacks.first())
    }

    @Test
    fun `unknown app fallback defaults to the apps own icon and persists every other choice`() = runBlocking {
        assertEquals("app_icon", store.unknownAppIconFallbackKey.first())
        store.setUnknownAppIconFallbackKey("ring")
        assertEquals("ring", store.unknownAppIconFallbackKey.first())
        store.setUnknownAppIconFallbackKey("monogram")
        assertEquals("monogram", store.unknownAppIconFallbackKey.first())
        store.setUnknownAppIconFallbackKey("app_icon")
        assertEquals("app_icon", store.unknownAppIconFallbackKey.first())
    }

    @Test
    fun `material symbols default is off for existing installs and persists when enabled`() = runBlocking {
        assertEquals(false, store.materialSymbolsDefault.first())
        store.setMaterialSymbolsDefault(true)
        assertEquals(true, store.materialSymbolsDefault.first())
        store.setMaterialSymbolsDefault(false)
        assertEquals(false, store.materialSymbolsDefault.first())
    }

    @Test
    fun `the home block offset is clamped, kept and reset to the default`() = runBlocking {
        assertEquals(0, store.homeBlockOffsetDp.first())

        store.setHomeBlockOffsetDp(120)
        assertEquals(120, store.homeBlockOffsetDp.first())

        store.setHomeBlockOffsetDp(5_000)
        assertEquals(LauncherSettingsStore.HOME_BLOCK_OFFSET_RANGE_DP.last, store.homeBlockOffsetDp.first())

        store.setHomeBlockOffsetDp(-5_000)
        assertEquals(LauncherSettingsStore.HOME_BLOCK_OFFSET_RANGE_DP.first, store.homeBlockOffsetDp.first())

        store.setHomeBlockOffsetDp(0)
        assertEquals(0, store.homeBlockOffsetDp.first())
    }

    @Test
    fun `respecting do not disturb is on by default`() = runBlocking {
        assertEquals(true, store.respectDoNotDisturb.first())
    }

    @Test
    fun `writing the do not disturb choice keeps it`() = runBlocking {
        store.setRespectDoNotDisturb(false)

        assertEquals(false, store.respectDoNotDisturb.first())

        store.setRespectDoNotDisturb(true)

        assertEquals(true, store.respectDoNotDisturb.first())
    }

    @Test
    fun `the system font starts off and can be turned on`() = runBlocking {
        assertEquals(false, store.useSystemFont.first())

        store.setUseSystemFont(true)

        assertEquals(true, store.useSystemFont.first())
    }

    @Test
    fun `writing an empty list clears the packs`() = runBlocking {
        store.setIconPacks(listOf("pack.one"))
        store.setIconPacks(emptyList())

        assertEquals(emptyList<String>(), store.iconPacks.first())
    }

    @Test
    fun `a fresh install follows the system theme`() = runBlocking {
        assertEquals(ThemeMode.System, store.themeMode.first())
    }

    @Test
    fun `every theme choice is stored and read back`() = runBlocking {
        for (mode in ThemeMode.entries) {
            store.setThemeMode(mode)

            assertEquals(mode, store.themeMode.first())
        }
    }

    @Test
    fun `an unknown stored theme reads as the system theme`() = runBlocking {
        preferences.edit { it[stringPreferencesKey("theme_mode")] = "FromTheFuture" }

        assertEquals(ThemeMode.System, store.themeMode.first())
    }

    @Test
    fun `a fresh install has chosen no icon shape`() = runBlocking {
        assertEquals(null, store.iconShape.first())
    }

    @Test
    fun `the chosen icon shape is kept`() = runBlocking {
        store.setIconShape("cookie7")

        assertEquals("cookie7", store.iconShape.first())
    }

    private fun cacheDir(): File = ApplicationProvider.getApplicationContext<Application>().cacheDir
}
