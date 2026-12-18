package dev.sebesta.dastlauncher.core.datastore.internal

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.UUID

/** The two install-ID copies on disk, and the IDs themselves. */
class InstallIdStorageTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun `a missing reference file reads as no id`() {
        assertNull(InstallIdFile(folder.root).read())
    }

    @Test
    fun `a blank reference file reads as no id`() {
        File(folder.root, InstallIdFile.FILE_NAME).writeText("  \n")

        assertNull(InstallIdFile(folder.root).read())
    }

    @Test
    fun `the reference id is trimmed on read`() {
        File(folder.root, InstallIdFile.FILE_NAME).writeText("  some-id\n")

        assertEquals("some-id", InstallIdFile(folder.root).read())
    }

    @Test
    fun `writing the reference id creates its directory and overwrites`() {
        val dir = File(folder.root, "no_backup")
        val file = InstallIdFile(dir)

        file.write("first-id")
        file.write("second-id")

        assertEquals("second-id", file.read())
    }

    @Test
    fun `the settings copy round trips and starts missing`() = runTest {
        val store = PreferenceDataStoreFactory.create(
            produceFile = { File(folder.root, "settings.preferences_pb") },
        )
        val installId = DataStoreInstallId(store)

        assertNull(installId.installId())

        installId.writeInstallId("settings-id")
        assertEquals("settings-id", installId.installId())
        assertEquals("settings-id", store.data.first().asMap().values.single())
    }

    @Test
    fun `new install ids are random uuids`() {
        val first = newInstallId()
        val second = newInstallId()

        UUID.fromString(first)
        UUID.fromString(second)
        assertNotEquals(first, second)
    }
}
