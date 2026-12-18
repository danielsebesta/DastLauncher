package dev.sebesta.dastlauncher.core.datastore

import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The interface-level defaults a store that does not override them inherits, and the install states. */
class SettingsDefaultsTest {
    /** Only the abstract members; everything with a default is inherited. */
    private class MinimalStore : LauncherSettingsStore {
        override val iconPacks: Flow<List<String>> = flowOf(emptyList())
        override val respectDoNotDisturb: Flow<Boolean> = flowOf(true)
        override val themeMode: Flow<ThemeMode> = flowOf(ThemeMode.System)
        override val iconShape: Flow<String?> = flowOf(null)
        override val useSystemFont: Flow<Boolean> = flowOf(false)

        override suspend fun setIconPacks(ordered: List<String>) = Unit

        override suspend fun setRespectDoNotDisturb(respect: Boolean) = Unit

        override suspend fun setThemeMode(mode: ThemeMode) = Unit

        override suspend fun setIconShape(key: String) = Unit

        override suspend fun setUseSystemFont(value: Boolean) = Unit
    }

    @Test
    fun `the inherited defaults are material symbols off app icon and no offset`() = runTest {
        val store = MinimalStore()

        assertFalse(store.materialSymbolsDefault.first())
        assertEquals("app_icon", store.unknownAppIconFallbackKey.first())
        assertEquals(0, store.homeBlockOffsetDp.first())
        // The inherited setters accept and ignore.
        store.setMaterialSymbolsDefault(true)
        store.setUnknownAppIconFallbackKey("ring")
        store.setHomeBlockOffsetDp(120)
        assertFalse(store.materialSymbolsDefault.first())
    }

    @Test
    fun `the home block offset range is the documented one`() {
        assertEquals(-32, LauncherSettingsStore.HOME_BLOCK_OFFSET_RANGE_DP.first)
        assertEquals(600, LauncherSettingsStore.HOME_BLOCK_OFFSET_RANGE_DP.last)
    }

    @Test
    fun `only discarded transferred data reports itself as found`() {
        assertFalse(InstallState.FreshInstall.transferredDataFound)
        assertFalse(InstallState.Unchanged.transferredDataFound)
        assertTrue(InstallState.TransferredDataDiscarded.transferredDataFound)
        assertFalse(InstallState.SettingsCopyRestored.transferredDataFound)
        assertEquals(4, InstallState.entries.size)
    }

    @Test
    fun `the action button offers exactly search and camera`() {
        assertEquals(listOf(ActionButtonAction.Search, ActionButtonAction.Camera), ActionButtonAction.entries)
    }
}
