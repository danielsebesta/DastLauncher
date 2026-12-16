package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.atomic.AtomicLong

private const val BYTES_PER_MEGABYTE = 1024L * 1024L
private const val DEFAULT_CACHE_MEGABYTES = 24L
private const val FORMAT_VERSION = 1
private const val PNG_QUALITY = 100
private const val TEMP_FILE_SUFFIX = ".tmp"
private const val BYTE_MASK = 0xFF

/**
 * Bounded disk cache under `context.cacheDir/icons` holding rendered app icon bitmaps and their [AppIconKind].
 *
 * **Privacy guard:** NEVER writes icons of a Private Space profile to disk. Personal and work (and clone) profiles
 * only; every read and write checks [isPrivateProfile] first and refuses private profiles.
 *
 * Writes go through a temporary file and an atomic rename so a half-written bitmap is never read back. When the
 * directory exceeds [maxBytes] (24 MB by default), the oldest files by `lastModified` are evicted first. Callers
 * must run reads and writes off the main thread.
 */
internal class IconDiskCache(
    private val directory: File,
    private val maxBytes: Long = DEFAULT_MAX_BYTES,
    private val isPrivateProfile: (Long) -> Boolean = { false },
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val lock = Any()
    private val tempCounter = AtomicLong(0L)

    /** Reads a cached icon for [key], or null on miss, corruption or private profile. */
    fun read(key: IconDiskCacheKey, expectedPaletteHash: Int = 0): RenderedIcon? {
        if (isPrivateProfile(key.profileSerial)) return null
        val file = File(directory, key.fileName)
        if (!file.isFile) return null
        val decoded = decodeFile(file, expectedPaletteHash)
        if (decoded == null) {
            runCatching { file.delete() }
            return null
        }
        runCatching { file.setLastModified(clock()) }
        return decoded
    }

    /** Reads only the cached [AppIconKind] header for [key], or null when absent or private. */
    fun readKind(key: IconDiskCacheKey): AppIconKind? {
        if (isPrivateProfile(key.profileSerial)) return null
        val file = File(directory, key.fileName)
        if (!file.isFile) return null
        return try {
            DataInputStream(BufferedInputStream(FileInputStream(file))).use { input ->
                readKindHeader(input)?.kind
            }
        } catch (_: IOException) {
            runCatching { file.delete() }
            null
        }
    }

    /**
     * Atomically writes [icon] for [key] and evicts oldest entries if total size exceeds [maxBytes]. Refuses private
     * profiles outright.
     */
    fun write(key: IconDiskCacheKey, icon: RenderedIcon, paletteHash: Int = 0) {
        if (isPrivateProfile(key.profileSerial)) return
        if (maxBytes <= 0L) return
        val tempFile = createTempFile(key.fileName) ?: return
        val wrote = try {
            DataOutputStream(BufferedOutputStream(FileOutputStream(tempFile))).use { output ->
                output.writeByte(FORMAT_VERSION)
                output.writeByte(icon.kind.ordinal)
                output.writeInt(paletteHash)
                icon.bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, output)
            }
        } catch (_: IOException) {
            false
        } catch (_: SecurityException) {
            false
        }
        if (!wrote) {
            runCatching { tempFile.delete() }
            return
        }
        val targetFile = File(directory, key.fileName)
        synchronized(lock) {
            if (isPrivateProfile(key.profileSerial)) {
                runCatching { tempFile.delete() }
                return
            }
            if (!moveAtomically(tempFile, targetFile)) {
                runCatching { tempFile.delete() }
                return
            }
            runCatching { targetFile.setLastModified(clock()) }
            evictIfNeededLocked()
        }
    }

    /** Deletes all cached entries belonging to [profileSerial]. */
    fun evictProfile(profileSerial: Long) {
        val prefix = "${profileSerial}_"
        synchronized(lock) {
            iconFilesLocked().filter { it.name.startsWith(prefix) }.forEach { it.delete() }
        }
    }

    /** Deletes all cached entries belonging to [packageName] across non-private profiles. */
    fun evictPackage(packageName: String) {
        val segment = "_${IconDiskCacheKey.packageHash(packageName)}_"
        synchronized(lock) {
            iconFilesLocked().filter { segment in it.name }.forEach { it.delete() }
        }
    }

    /** Removes every cached icon and temporary file. */
    fun clear() {
        synchronized(lock) {
            directory.listFiles()?.forEach { file ->
                if (file.isFile) file.delete()
            }
        }
    }

    fun totalSizeBytes(): Long = synchronized(lock) {
        iconFilesLocked().sumOf { it.length() }
    }

    private fun decodeFile(file: File, expectedPaletteHash: Int): RenderedIcon? = try {
        DataInputStream(BufferedInputStream(FileInputStream(file))).use { input ->
            val header = readKindHeader(input) ?: return null
            if (header.kind.usesTintPalette() && header.paletteHash != expectedPaletteHash) {
                return null
            }
            val bitmap = BitmapFactory.decodeStream(input) ?: return null
            RenderedIcon(bitmap, header.kind)
        }
    } catch (_: IOException) {
        null
    }

    private fun createTempFile(baseName: String): File? = try {
        if (!directory.exists() && !directory.mkdirs() && !directory.isDirectory) {
            null
        } else {
            File(directory, "$baseName.${tempCounter.incrementAndGet()}$TEMP_FILE_SUFFIX")
        }
    } catch (_: SecurityException) {
        null
    }

    private fun evictIfNeededLocked() {
        val files = iconFilesLocked()
        var total = files.sumOf { it.length() }
        if (total <= maxBytes) return
        val ordered = files.sortedBy { it.lastModified() }
        for (file in ordered) {
            if (total <= maxBytes) break
            val length = file.length()
            if (file.delete()) {
                total -= length
            }
        }
    }

    private fun iconFilesLocked(): List<File> =
        directory.listFiles { file -> file.isFile && IconDiskCacheKey.isIconFileName(file.name) }?.toList().orEmpty()

    companion object {
        const val DEFAULT_MAX_BYTES: Long = DEFAULT_CACHE_MEGABYTES * BYTES_PER_MEGABYTE
        const val DIRECTORY_NAME = "icons"
    }
}

private class IconFileHeader(
    val kind: AppIconKind,
    val paletteHash: Int,
)

private fun readKindHeader(input: DataInputStream): IconFileHeader? {
    val version = input.read()
    val kindOrdinal = input.read()
    if (version != FORMAT_VERSION || kindOrdinal < 0) return null
    val kind = AppIconKind.entries.getOrNull(kindOrdinal and BYTE_MASK) ?: return null
    val paletteHash = input.readInt()
    return IconFileHeader(kind, paletteHash)
}

private fun AppIconKind.usesTintPalette(): Boolean =
    this == AppIconKind.Symbol || this == AppIconKind.Monogram

private fun moveAtomically(source: File, target: File): Boolean = try {
    Files.move(
        source.toPath(),
        target.toPath(),
        StandardCopyOption.REPLACE_EXISTING,
        StandardCopyOption.ATOMIC_MOVE,
    )
    true
} catch (_: AtomicMoveNotSupportedException) {
    try {
        Files.move(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        true
    } catch (_: IOException) {
        false
    }
} catch (_: IOException) {
    false
} catch (_: SecurityException) {
    false
}
