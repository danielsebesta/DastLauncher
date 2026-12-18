package dev.sebesta.dastlauncher.data.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream

/** Staging, validating and installing a picked font file; a refusal keeps nothing. */
class CustomFontFilesStagingTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun files(
        validator: (File) -> Boolean = { true },
        newFileName: () -> String = { "font-fixed" },
    ): Pair<File, CustomFontFiles> {
        val directory = File(temporaryFolder.root, "fonts")
        return directory to CustomFontFiles(directory, validator, newFileName)
    }

    private fun stageBytes(store: CustomFontFiles, bytes: ByteArray): CustomFontFiles.StageResult =
        store.stage(ByteArrayInputStream(bytes))

    @Test
    fun `a staged font installs under its final name with its display name`() {
        val (directory, store) = files()
        val staged = stageBytes(store, byteArrayOf(1, 2, 3)) as CustomFontFiles.StageResult.Staged

        // Staged copies hide under a dot name, so settings can never resolve a half copy.
        assertTrue(staged.file.name.startsWith(".staging-"))
        val installed = store.install(staged.file, "My Font")

        assertEquals(CustomFont(fileName = "font-fixed", displayName = "My Font"), installed)
        assertEquals(listOf(1, 2, 3), File(directory, "font-fixed").readBytes().map { it.toInt() })
        assertFalse(staged.file.exists())
        assertEquals(File(directory, "font-fixed"), store.file(installed!!))
    }

    @Test
    fun `a font the validator refuses is deleted and installs nothing`() {
        val (directory, store) = files(validator = { false })
        val staged = stageBytes(store, byteArrayOf(9)) as CustomFontFiles.StageResult.Staged

        assertNull(store.install(staged.file, "Not A Font"))
        assertFalse(staged.file.exists())
        assertTrue(directory.listFiles().isNullOrEmpty())
    }

    @Test
    fun `staging refuses a copy over the size cap and keeps nothing`() {
        val (directory, store) = files()
        val oversized = ByteArray((CustomFontFiles.MAX_FONT_BYTES + 1).toInt())

        assertEquals(CustomFontFiles.StageResult.TooLarge, stageBytes(store, oversized))
        assertTrue(directory.listFiles().isNullOrEmpty())
    }

    @Test
    fun `a copy exactly at the size cap stages`() {
        val (_, store) = files()
        val atCap = ByteArray(CustomFontFiles.MAX_FONT_BYTES.toInt())

        val staged = stageBytes(store, atCap) as CustomFontFiles.StageResult.Staged

        assertEquals(CustomFontFiles.MAX_FONT_BYTES, staged.file.length())
    }

    @Test
    fun `a failing stream stages nothing and reports the failure`() {
        val (directory, store) = files()
        val broken = object : InputStream() {
            override fun read(): Int = throw IOException("gone")

            override fun read(bytes: ByteArray, offset: Int, length: Int): Int = throw IOException("gone")
        }

        val result = store.stage(broken)

        assertTrue(result is CustomFontFiles.StageResult.Failed)
        assertEquals("gone", (result as CustomFontFiles.StageResult.Failed).cause.message)
        assertTrue(directory.listFiles().isNullOrEmpty())
    }

    @Test
    fun `the display name is capped and may be absent`() {
        // Two installs need two final names: renaming onto an existing file is refused on Windows.
        var count = 0
        val (_, store) = files(newFileName = { "font-${count++}" })
        val staged = stageBytes(store, byteArrayOf(1)) as CustomFontFiles.StageResult.Staged

        val installed = store.install(staged.file, "x".repeat(500))

        assertEquals(120, installed!!.displayName!!.length)

        val second = stageBytes(store, byteArrayOf(2)) as CustomFontFiles.StageResult.Staged
        assertNull(store.install(second.file, null)!!.displayName)
    }

    @Test
    fun `file is null for a missing font and delete of a missing font is quiet`() {
        val (_, store) = files()
        val missing = CustomFont(fileName = "font-gone")

        assertNull(store.file(missing))
        store.delete(missing)
    }

    @Test
    fun `delete removes the stored file`() {
        val (_, store) = files()
        val staged = stageBytes(store, byteArrayOf(1)) as CustomFontFiles.StageResult.Staged
        val installed = store.install(staged.file, null)!!

        store.delete(installed)

        assertNull(store.file(installed))
    }

    @Test
    fun `deleteAll removes stored and staged files and the directory`() {
        val (directory, store) = files()
        val staged = stageBytes(store, byteArrayOf(1)) as CustomFontFiles.StageResult.Staged
        store.install(staged.file, null)
        stageBytes(store, byteArrayOf(2))

        store.deleteAll()

        assertFalse(directory.exists())
    }

    @Test
    fun `staging does not close the caller's stream`() {
        val (_, store) = files()
        var closed = false
        val input = object : ByteArrayInputStream(byteArrayOf(1, 2)) {
            override fun close() {
                closed = true
                super.close()
            }
        }

        store.stage(input)

        assertFalse(closed)
    }
}
