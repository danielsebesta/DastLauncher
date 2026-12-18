package dev.sebesta.dastlauncher.core.datastore.internal

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Discarding another install's data: everything goes except the open settings store's file. */
class StoredDataTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun `siblings are deleted recursively and the kept file stays`() {
        val files = File(folder.root, "files").apply { mkdirs() }
        val kept = File(files, "settings.preferences_pb").apply { writeText("settings") }
        val nested = File(files, "library/nested.db").apply {
            parentFile!!.mkdirs()
            writeText("another install")
        }
        val loose = File(files, "cache-entry").apply { writeText("another install") }

        StoredData(listOf(files), kept).delete()

        assertTrue(kept.exists())
        assertFalse(nested.exists())
        assertFalse(File(files, "library").exists())
        assertFalse(loose.exists())
    }

    @Test
    fun `the directory holding the kept file is left in place`() {
        val files = File(folder.root, "files").apply { mkdirs() }
        val kept = File(files, "datastore/settings.preferences_pb").apply {
            parentFile!!.mkdirs()
            writeText("settings")
        }
        val siblingStore = File(files, "datastore/usage.preferences_pb").apply { writeText("usage") }
        val outside = File(files, "library.db").apply { writeText("another install") }

        StoredData(listOf(files), kept).delete()

        // The registry clears the other stores through their DataStores instead; only the kept
        // file's ancestor chain survives the file-level delete.
        assertTrue(kept.exists())
        assertTrue(siblingStore.exists())
        assertFalse(outside.exists())
    }

    @Test
    fun `missing directories are skipped without failing`() {
        val kept = File(folder.root, "settings.preferences_pb")

        StoredData(listOf(File(folder.root, "no-such-dir")), kept).delete()
    }

    @Test
    fun `every listed directory is emptied`() {
        val first = File(folder.root, "files").apply { mkdirs() }
        val second = File(folder.root, "cache").apply { mkdirs() }
        val kept = File(first, "settings.preferences_pb").apply { writeText("settings") }
        File(first, "a").writeText("x")
        File(second, "b").writeText("x")

        StoredData(listOf(first, second), kept).delete()

        assertTrue(kept.exists())
        assertFalse(File(first, "a").exists())
        assertFalse(File(second, "b").exists())
    }
}
