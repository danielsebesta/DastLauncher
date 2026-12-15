package dev.sebesta.dastlauncher.data.settings

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.UUID

/**
 * The file operations behind [CustomFontStore], kept free of Android types so the JVM tests can drive them:
 * staging a copy under the size cap, validating it with an injected loader and moving it to its final name.
 *
 * Staged copies live inside [directory] under a dot name, so the move to the final name is a same-volume rename
 * and a crashed import cannot leave a half file under a name settings could resolve.
 */
internal class CustomFontFiles(
    private val directory: File,
    private val validator: (File) -> Boolean,
    private val newFileName: () -> String = { "font-${UUID.randomUUID()}" },
) {
    /** The stored file [font] names, or null when it is not there. */
    fun file(font: CustomFont): File? = File(directory, font.fileName).takeIf { it.isFile }

    /** Deletes the stored file [font] names; a missing file is not an error. */
    fun delete(font: CustomFont) {
        File(directory, font.fileName).delete()
    }

    /** Deletes every stored and staged font file; the directory itself goes too. */
    fun deleteAll() {
        directory.deleteRecursively()
    }

    /**
     * Copies [input] into the staging area, giving up as soon as it passes [MAX_FONT_BYTES]. The stream is not
     * closed here; the caller owns it.
     */
    fun stage(input: InputStream): StageResult {
        directory.mkdirs()
        val staged = File(directory, ".staging-${UUID.randomUUID()}")
        var total = 0L
        var oversized = false
        try {
            staged.outputStream().use { output ->
                val buffer = ByteArray(COPY_BUFFER_BYTES)
                var read = input.read(buffer)
                while (read >= 0 && !oversized) {
                    total += read
                    // The delete waits for the stream to close: Windows refuses to remove an open file.
                    oversized = total > MAX_FONT_BYTES
                    if (!oversized) {
                        output.write(buffer, 0, read)
                        read = input.read(buffer)
                    }
                }
            }
        } catch (failure: IOException) {
            staged.delete()
            return StageResult.Failed(failure)
        }
        if (oversized) {
            staged.delete()
            return StageResult.TooLarge
        }
        return StageResult.Staged(staged)
    }

    /**
     * Validates a staged file and moves it under its final name. An invalid file is deleted and yields null, so
     * a refused import never keeps bytes.
     */
    fun install(staged: File, displayName: String?): CustomFont? {
        if (!validator(staged)) {
            staged.delete()
            return null
        }
        val fileName = newFileName()
        val target = File(directory, fileName)
        val moved = staged.renameTo(target) || runCatching {
            staged.copyTo(target, overwrite = false)
            staged.delete()
            true
        }.getOrDefault(false)
        if (!moved) {
            target.delete()
            return null
        }
        return CustomFont(fileName = fileName, displayName = displayName?.take(MAX_DISPLAY_NAME))
    }

    /** How [stage] ended: the staged file, over the cap, or an I/O failure. */
    internal sealed interface StageResult {
        data class Staged(val file: File) : StageResult

        data object TooLarge : StageResult

        data class Failed(val cause: IOException) : StageResult
    }

    companion object {
        /** A font file larger than this is refused; real font files are a few hundred kilobytes at most. */
        const val MAX_FONT_BYTES = 4L * 1024 * 1024

        private const val MAX_DISPLAY_NAME = 120
        private const val COPY_BUFFER_BYTES = 64 * 1024
    }
}
