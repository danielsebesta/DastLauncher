package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.SettingKey
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class BackupUnreadStoreTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val writtenOn = LocalDate.of(2026, 12, 31)

    @Test
    fun anExportIsRefusedWhileAStoreCannotBeRead() = runTest {
        val fixture = BridgeFixture(context)
        fixture.storedData.readable = false

        assertRefused { fixture.exportSource().exportRequest(writtenOn) }

        fixture.storedData.readable = true
        assertEquals(writtenOn, fixture.exportSource().exportRequest(writtenOn).writtenOn)
    }

    @Test
    fun anExportDoesNotWaitForeverForAStoreThatNeverLoads() = runTest {
        val fixture = BridgeFixture(context)
        fixture.musicApps.loaded = CompletableDeferred()

        assertRefused { fixture.exportSource().exportRequest(writtenOn) }
    }

    @Test
    fun anExportWaitsForAStoreThatLoadsAMomentLater() = runTest {
        val fixture = BridgeFixture(context)
        fixture.musicApps.loaded = CompletableDeferred()
        val export = async { fixture.exportSource().exportRequest(writtenOn) }
        runCurrent()

        fixture.musicApps.marked.value = setOf("com.example.music")
        fixture.musicApps.loaded.complete(Unit)

        assertEquals(
            listOf("com.example.music"),
            BackupCodec.export(export.await()).settings.lists[SettingKey.MUSIC_APP_PACKAGES],
        )
    }

    @Test
    fun aRestoreIsRefusedBeforeItTouchesTheUndoCopyOrTheSettings() = runTest {
        val fixture = BridgeFixture(context)
        val earlierCopy = byteArrayOf(1, 2, 3)
        fixture.undo.save(earlierCopy)
        val iconPacks = fixture.launcher.iconPacks.first()
        fixture.storedData.readable = false

        assertRefused { fixture.applier().apply(plannedRestore()) }

        assertArrayEquals(earlierCopy, fixture.undo.savedBytes)
        assertEquals(iconPacks, fixture.launcher.iconPacks.first())
    }

    @Test
    fun anImportIsNotComparedWithSettingsThatCannotBeRead() = runTest {
        val fixture = BridgeFixture(context)
        val document = BackupCodec.export(fixture.exportSource().exportRequest(writtenOn))
        fixture.storedData.readable = false

        assertRefused {
            fixture.importSource().importRequest(
                ready = BackupReady(document = document, invalidSections = emptySet()),
                selected = BackupSection.entries.toSet(),
            )
        }
    }

    private suspend fun assertRefused(block: suspend () -> Unit) {
        val failure = runCatching { block() }.exceptionOrNull()
        assertTrue("$failure", failure is IOException)
    }
}
