package dev.sebesta.dastlauncher.data.settings

import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class IconTweaksSettingsRepositoryTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val scopes = mutableListOf<CoroutineScope>()

    @After
    fun stopStores() {
        scopes.forEach { it.cancel() }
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
        val tweaks = IconTweaks(contrastPercent = 40, invert = true)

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
