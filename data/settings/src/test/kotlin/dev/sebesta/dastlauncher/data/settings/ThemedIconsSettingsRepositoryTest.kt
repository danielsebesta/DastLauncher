package dev.sebesta.dastlauncher.data.settings

import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import dev.sebesta.dastlauncher.core.datastore.ActionButtonAction
import dev.sebesta.dastlauncher.core.datastore.HomeSettingsStore
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import dev.sebesta.dastlauncher.core.datastore.HomeSettings as StoredHomeSettings

/**
 * The themed-icons switch in the settings store: off on a fresh install, stored under its backup wire name
 * `themed_icons`, and read back through the one appearance model. The delegated stores are fakes whose own storage
 * `:core:datastore` tests; each test writes at most once to the file, for the reason the repository test documents.
 */
class ThemedIconsSettingsRepositoryTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val scopes = mutableListOf<CoroutineScope>()

    @After
    fun stopStores() {
        scopes.forEach { it.cancel() }
    }

    @Test
    fun anEmptyFileReadsThemedIconsAsOff() = runTest {
        val repository = PreferencesSettingsRepository(
            store(),
            FakeLauncherSettingsStore(),
            FakeHomeSettingsStore(),
            NoCustomFonts(),
        )

        assertEquals(false, repository.appearance.first().themedIcons)
        assertEquals(AppearanceSettings(), repository.appearance.first())
    }

    @Test
    fun theThemedIconsChoiceIsStoredUnderItsBackupName() = runTest {
        val store = store()
        val repository =
            PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore(), NoCustomFonts())

        repository.setThemedIcons(on = true)

        assertEquals(true, repository.appearance.first().themedIcons)
        assertEquals(true, store.data.first()[booleanPreferencesKey("themed_icons")])
    }

    @Test
    fun aStoredThemedIconsFlagIsReadIntoTheAppearance() = runTest {
        val store = store()
        store.edit { it[booleanPreferencesKey("themed_icons")] = true }
        val repository =
            PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore(), NoCustomFonts())

        assertEquals(true, repository.appearance.first().themedIcons)
    }

    @Test
    fun theIconTweaksAreStoredAndReadBackThroughTheAppearance() = runTest {
        val repository =
            PreferencesSettingsRepository(
                store(),
                FakeLauncherSettingsStore(),
                FakeHomeSettingsStore(),
                NoCustomFonts(),
            )
        val tweaks = IconTweaks(deriveGlyph = true, contrastPercent = 40, invert = true)

        repository.setIconTweaks(tweaks)

        assertEquals(tweaks, repository.appearance.first().iconTweaks)
    }

    @Test
    fun aContrastOutsideTheRangeIsClampedWhenStored() = runTest {
        val repository =
            PreferencesSettingsRepository(
                store(),
                FakeLauncherSettingsStore(),
                FakeHomeSettingsStore(),
                NoCustomFonts(),
            )

        repository.setIconTweaks(IconTweaks(contrastPercent = 500))

        assertEquals(IconTweaks.MAX_CONTRAST_PERCENT, repository.appearance.first().iconTweaks.contrastPercent)
    }

    private fun store(): DataStore<Preferences> {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        scopes += scope
        return PreferenceDataStoreFactory.create(scope = scope) { File(temporaryFolder.root, FILE_NAME) }
    }

    private class FakeHomeSettingsStore(
        initial: StoredHomeSettings = StoredHomeSettings(),
    ) : HomeSettingsStore {
        private val stored = MutableStateFlow(initial)

        override val settings: Flow<StoredHomeSettings> = stored

        override suspend fun setShowAlphabetOnHome(show: Boolean) {
            stored.value = stored.value.copy(showAlphabetOnHome = show)
        }

        override suspend fun setHomeDimPercent(percent: Int) {
            stored.value = stored.value.copy(homeDimPercent = percent)
        }

        override suspend fun setActionButtonActions(tap: ActionButtonAction, swipeUp: ActionButtonAction) {
            stored.value = stored.value.copy(actionButtonTap = tap, actionButtonSwipeUp = swipeUp)
        }
    }

    private class FakeLauncherSettingsStore : LauncherSettingsStore {
        private val theme = MutableStateFlow(ThemeMode.System)
        private val packs = MutableStateFlow<List<String>>(emptyList())
        private val respectDnd = MutableStateFlow(true)
        private val shape = MutableStateFlow<String?>(null)
        private val systemFont = MutableStateFlow(false)

        override val iconPacks: Flow<List<String>> = packs
        override val respectDoNotDisturb: Flow<Boolean> = respectDnd
        override val themeMode: StateFlow<ThemeMode> = theme
        override val iconShape: Flow<String?> = shape
        override val useSystemFont: Flow<Boolean> = systemFont

        override suspend fun setIconPacks(ordered: List<String>) {
            packs.value = ordered
        }

        override suspend fun setRespectDoNotDisturb(respect: Boolean) {
            respectDnd.value = respect
        }

        override suspend fun setThemeMode(mode: ThemeMode) {
            theme.value = mode
        }

        override suspend fun setIconShape(key: String) {
            shape.value = key
        }

        override suspend fun setUseSystemFont(value: Boolean) {
            systemFont.value = value
        }
    }

    private class NoCustomFonts : CustomFontStore {
        override suspend fun import(uri: Uri): FontImportResult =
            FontImportResult.Rejected(FontImportResult.Rejection.Unreadable)

        override fun file(font: CustomFont): File? = null

        override fun delete(font: CustomFont) = Unit
    }

    private companion object {
        const val FILE_NAME = "settings.preferences_pb"
    }
}
