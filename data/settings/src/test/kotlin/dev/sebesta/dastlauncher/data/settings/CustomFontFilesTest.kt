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

/** The file operations behind the custom font store: the cap, the validation gate and the cleanup. */
class CustomFontFilesTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun files(
        validator: (File) -> Boolean = { true },
        newFileName: () -> String = { "font-1" },
    ) = CustomFontFiles(File(temporaryFolder.root, "fonts"), validator, newFileName)

    @Test
    fun aFileWithinTheCapIsStagedWithItsBytes() {
        val files = files()
        val bytes = ByteArray(1024) { it.toByte() }

        val staged = files.stage(ByteArrayInputStream(bytes))

        val file = (staged as CustomFontFiles.StageResult.Staged).file
        assertTrue(file.isFile)
        assertTrue(file.readBytes() contentEquals bytes)
    }

    @Test
    fun aFileOverTheCapIsRefusedAndNothingIsKept() {
        val files = files()
        val input = ByteArray(CustomFontFiles.MAX_FONT_BYTES.toInt() + 1)

        val staged = files.stage(ByteArrayInputStream(input))

        assertEquals(CustomFontFiles.StageResult.TooLarge, staged)
        assertTrue(File(temporaryFolder.root, "fonts").listFiles().isNullOrEmpty())
    }

    @Test
    fun anInstalledFontGetsItsFinalNameAndKeepsItsBytes() {
        val files = files(newFileName = { "font-9" })
        val staged = files.stage(ByteArrayInputStream(byteArrayOf(1, 2, 3))) as CustomFontFiles.StageResult.Staged

        val font = files.install(staged.file, "Inter")

        assertEquals(CustomFont("font-9", "Inter"), font)
        assertEquals(byteArrayOf(1, 2, 3).toList(), files.file(font!!)!!.readBytes().toList())
    }

    @Test
    fun anInvalidFontIsDeletedAndNeverKept() {
        val files = files(validator = { false })
        val staged = files.stage(ByteArrayInputStream(byteArrayOf(1))) as CustomFontFiles.StageResult.Staged

        val font = files.install(staged.file, "Not a font")

        assertNull(font)
        assertTrue(File(temporaryFolder.root, "fonts").listFiles().isNullOrEmpty())
    }

    @Test
    fun aLongDisplayNameIsCutToWhatTheRowCanShow() {
        val files = files()
        val staged = files.stage(ByteArrayInputStream(byteArrayOf(1))) as CustomFontFiles.StageResult.Staged

        val font = files.install(staged.file, "x".repeat(200))

        assertEquals(120, font!!.displayName!!.length)
    }

    @Test
    fun deleteRemovesOnlyTheNamedFileAndDeleteAllClearsTheDirectory() {
        val files = files()
        val font = files.install(
            (files.stage(ByteArrayInputStream(byteArrayOf(1))) as CustomFontFiles.StageResult.Staged).file,
            null,
        )!!
        assertTrue(files.file(font)!!.isFile)

        files.delete(font)

        assertNull(files.file(font))
        files.deleteAll()
        assertFalse(File(temporaryFolder.root, "fonts").exists())
    }
}
