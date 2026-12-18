package dev.sebesta.dastlauncher.data.settings

import androidx.datastore.preferences.core.mutablePreferencesOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.file.Files

/**
 * A stored custom-font reference is a plain name inside the fonts directory, never a path: a planted or
 * backup-restored traversal name must not resolve, be published, or delete a file outside that directory.
 */
class CustomFontPathTraversalTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val fontsDirectory: File get() = File(temporaryFolder.root, "fonts")

    private fun store(newFileName: () -> String = { "font-fixed" }): CustomFontFiles =
        CustomFontFiles(fontsDirectory, { true }, newFileName)

    /** A file outside the fonts directory, where a traversal reference would point. */
    private fun outsideFile(): File {
        fontsDirectory.mkdirs()
        return File(temporaryFolder.root, "secret").apply { writeText("not a font") }
    }

    @Test
    fun `a traversal reference neither resolves nor deletes the outside file`() {
        val outside = outsideFile()
        val store = store()

        for (name in listOf("../secret", "../../secret", "fonts/../../secret", "./../secret")) {
            assertNull(name, store.file(CustomFont(name)))
            store.delete(CustomFont(name))
            assertTrue(name, outside.isFile)
        }
        assertEquals("not a font", outside.readText())
    }

    @Test
    fun `an absolute or nested reference neither resolves nor deletes`() {
        val outside = outsideFile()
        val nested = File(fontsDirectory, "nested/font-1").apply {
            parentFile?.mkdirs()
            writeText("nested")
        }
        val store = store()

        for (name in listOf(outside.absolutePath, "nested/font-1", "..\\secret", "nested\\font-1")) {
            assertNull(name, store.file(CustomFont(name)))
            store.delete(CustomFont(name))
        }
        assertTrue(outside.isFile)
        assertTrue(nested.isFile)
    }

    @Test
    fun `dot blank and padded references resolve to nothing and delete nothing`() {
        val outside = outsideFile()
        val store = store()

        for (name in listOf(".", "..", "", " ", " font-1", "font-1 ")) {
            assertNull(name, store.file(CustomFont(name)))
            store.delete(CustomFont(name))
        }
        assertTrue(outside.isFile)
        assertTrue(fontsDirectory.isDirectory)
    }

    @Test
    fun `a link inside the fonts directory pointing out neither resolves nor deletes its target`() {
        val outside = outsideFile()
        val link = File(fontsDirectory, "font-link")
        Files.createSymbolicLink(link.toPath(), outside.toPath())
        val store = store()

        assertNull(store.file(CustomFont("font-link")))
        store.delete(CustomFont("font-link"))

        assertTrue(outside.isFile)
        assertTrue(Files.isSymbolicLink(link.toPath()))
    }

    @Test
    fun `a plain stored name still resolves and deletes inside the fonts directory`() {
        fontsDirectory.mkdirs()
        val font = File(fontsDirectory, "font-1234").apply { writeText("font bytes") }
        val store = store()

        assertEquals(font, store.file(CustomFont("font-1234")))
        store.delete(CustomFont("font-1234"))
        assertFalse(font.exists())

        // A missing plain name is still just missing, not an error.
        assertNull(store.file(CustomFont("font-missing")))
        store.delete(CustomFont("font-missing"))
    }

    @Test
    fun `install refuses a generated name that would land outside and keeps nothing`() {
        val outside = outsideFile()
        val store = store(newFileName = { "../secret" })
        val staged = store.stage(ByteArrayInputStream(byteArrayOf(1, 2, 3)))
            as CustomFontFiles.StageResult.Staged

        assertNull(store.install(staged.file, "My Font"))

        assertFalse(staged.file.exists())
        assertEquals("not a font", outside.readText())
        assertTrue(fontsDirectory.listFiles().isNullOrEmpty())
    }

    @Test
    fun `a stored traversal reference reads as no custom font`() {
        for (name in listOf("../secret", "/data/data/secret", "nested/font-1", "..", " font-1")) {
            val preferences = mutablePreferencesOf(
                StoredKeys.CustomFontFile to name,
                StoredKeys.CustomFontName to "My Font",
            )
            assertNull(name, preferences.customFont())
        }

        val legitimate = mutablePreferencesOf(
            StoredKeys.CustomFontFile to "font-1234",
            StoredKeys.CustomFontName to "My Font",
        )
        assertEquals(CustomFont("font-1234", "My Font"), legitimate.customFont())
    }
}
