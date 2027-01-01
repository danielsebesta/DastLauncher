package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupSection
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class BackupIconPackImportTest {
    @Test
    fun anIconPackKnownOnlyToTheCatalogCountsAsInstalled() = runTest {
        val fixture = BridgeFixture(ApplicationProvider.getApplicationContext<Context>())
        fixture.launcher.setIconPacks(listOf("com.example.chosen"))
        val exported = BackupCodec.export(fixture.exportSource().exportRequest(LocalDate.of(2026, 12, 12)))

        val request = fixture.importSource(iconPacks = listOf("com.example.adw")).importRequest(
            ready = BackupReady(document = exported, invalidSections = emptySet()),
            selected = BackupSection.entries.toSet(),
        )

        assertEquals(setOf("com.example.adw", "com.example.chosen"), request.device.installedIconPacks)
    }
}
