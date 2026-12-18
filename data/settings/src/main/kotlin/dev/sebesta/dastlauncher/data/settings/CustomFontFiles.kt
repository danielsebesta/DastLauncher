package dev.sebesta.dastlauncher.data.settings

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files
import java.util.UUID

/**
 * The file operations behind [CustomFontStore], kept free of Android types so the JVM tests can drive them:
 * staging a copy under the size cap, validating it with an injected loader and moving it to its final name.
 *
 * Staged copies live inside [directory] under a dot name, so the move to the final name is a same-volume rename
 * and a crashed import cannot leave a half file under a name settings could resolve.
 *
 * A [CustomFont.fileName] is only ever a plain name inside [directory] ([install] generates `font-<uuid>`), never a
 * path. The reference also travels through stored preferences and backup, so a planted or restored value such as
 * `../../databases/...` must not resolve, be published, or be deleted outside [directory]: [file] and [delete]
 * refuse any name that is not a single segment whose canonical parent is [directory] itself.
 */
internal class CustomFontFiles(
    private val directory: File,
    private val validator: (File) -> Boolean,
    private val newFileName: () -> String = { "font-${UUID.randomUUID()}" },
) {
    /** The stored file [font] names, or null when it is not there or the name is not a plain name in [directory]. */
    fun file(font: CustomFont): File? = resolve(font.fileName)?.takeIf { it.isFile }

    /**
     * Deletes the stored file [font] names; a missing file is not an error. A name that would resolve outside
     * [directory] deletes nothing.
     */
    fun delete(font: CustomFont) {
        resolve(font.fileName)?.delete()
    }

    /**
     * [fileName] as a file directly inside [directory], or null when it is not a plain stored name. The canonical
     * parent check also refuses a link inside [directory] that points out of it.
     */
    private fun resolve(fileName: String): File? {
        if (!fileName.isStoredCustomFontFileName()) return null
        val candidate = File(directory, fileName)
        // Symlinks are refused entirely: a name stored in preferences must only ever name a regular file
        // directly inside [directory]. A symlink can be created by a planted or restored reference.
        if (Files.isSymbolicLink(candidate.toPath())) return null
        return candidate.takeIf { it.canonicalFile.parentFile == directory.canonicalFile }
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
        // The generated name is ours, but it is still held to the stored-name rule: a name that would land
        // outside the fonts directory keeps nothing, exactly like a refused font.
        val target = resolve(fileName) ?: run {
            staged.delete()
            return null
        }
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

/**
 * True when this is a name [CustomFontFiles.install] could have stored: one plain segment, so it can only ever
 * name a file directly inside the fonts directory. Separators (either spelling), the dot segments, an absolute
 * path and a blank or padded name are all refused; a stored reference carrying one reads as no custom font.
 */
internal fun String.isStoredCustomFontFileName(): Boolean =
    isNotBlank() && trim() == this && this != "." && this != ".." && none { it == '/' || it == '\\' }
