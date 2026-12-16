package dev.sebesta.dastlauncher.data.apps

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Reads and writes the cold-start [AppCatalogSnapshot] in `cacheDir` so the first frame renders without waiting for
 * `PackageManager`. Private Space entries are never persisted.
 */
internal interface AppCatalogSnapshotStore {
    fun read(): AppCatalogSnapshot?

    fun write(snapshot: AppCatalogSnapshot)

    fun invalidate()

    object NoOp : AppCatalogSnapshotStore {
        override fun read(): AppCatalogSnapshot? = null

        override fun write(snapshot: AppCatalogSnapshot) = Unit

        override fun invalidate() = Unit
    }
}

internal class FileAppCatalogSnapshotStore(
    private val file: File,
    private val expectedFormatVersion: Int = AppCatalogSnapshot.CURRENT_FORMAT_VERSION,
) : AppCatalogSnapshotStore {
    private val lock = Any()
    private val json = Json {
        ignoreUnknownKeys = true
    }

    override fun read(): AppCatalogSnapshot? = synchronized(lock) {
        if (!file.isFile) return null
        val parsed = try {
            json.decodeFromString(AppCatalogSnapshot.serializer(), file.readText(Charsets.UTF_8))
        } catch (_: SerializationException) {
            runCatching { file.delete() }
            return null
        } catch (_: IllegalArgumentException) {
            runCatching { file.delete() }
            return null
        } catch (_: IOException) {
            return null
        }
        if (parsed.formatVersion != expectedFormatVersion || parsed.entries.isEmpty()) {
            runCatching { file.delete() }
            return null
        }
        parsed
    }

    override fun write(snapshot: AppCatalogSnapshot) {
        if (snapshot.entries.isEmpty()) {
            invalidate()
            return
        }
        val parent = file.parentFile ?: return
        val tempFile = File(parent, "${file.name}.tmp")
        synchronized(lock) {
            try {
                if (!parent.exists() && !parent.mkdirs() && !parent.isDirectory) return
                val payload = json.encodeToString(AppCatalogSnapshot.serializer(), snapshot)
                tempFile.writeText(payload, Charsets.UTF_8)
                moveAtomically(tempFile, file)
            } catch (_: IOException) {
                runCatching { tempFile.delete() }
            } catch (_: SecurityException) {
                runCatching { tempFile.delete() }
            }
        }
    }

    override fun invalidate() {
        synchronized(lock) {
            runCatching { file.delete() }
        }
    }

    private fun moveAtomically(source: File, target: File) {
        try {
            Files.move(
                source.toPath(),
                target.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE,
            )
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }

    companion object {
        const val FILE_NAME = "app_catalog_snapshot.json"
    }
}
