package dev.sebesta.dastlauncher.data.settings

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files
import java.util.UUID

internal class CustomFontFiles(
    private val directory: File,
    private val validator: (File) -> Boolean,
    private val newFileName: () -> String = { "font-${UUID.randomUUID()}" },
) {
    fun file(font: CustomFont): File? = resolve(font.fileName)?.takeIf { it.isFile }

    fun delete(font: CustomFont) {
        resolve(font.fileName)?.delete()
    }

    private fun resolve(fileName: String): File? {
        if (!fileName.isStoredCustomFontFileName()) return null
        val candidate = File(directory, fileName)
        if (Files.isSymbolicLink(candidate.toPath())) return null
        return candidate.takeIf { it.canonicalFile.parentFile == directory.canonicalFile }
    }

    fun deleteAll() {
        directory.deleteRecursively()
    }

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

    fun install(staged: File, displayName: String?): CustomFont? {
        if (!validator(staged)) {
            staged.delete()
            return null
        }
        val fileName = newFileName()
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

    internal sealed interface StageResult {
        data class Staged(val file: File) : StageResult

        data object TooLarge : StageResult

        data class Failed(val cause: IOException) : StageResult
    }

    companion object {
        const val MAX_FONT_BYTES = 4L * 1024 * 1024

        private const val MAX_DISPLAY_NAME = 120
        private const val COPY_BUFFER_BYTES = 64 * 1024
    }
}

internal fun String.isStoredCustomFontFileName(): Boolean =
    isNotBlank() && trim() == this && this != "." && this != ".." && none { it == '/' || it == '\\' }
