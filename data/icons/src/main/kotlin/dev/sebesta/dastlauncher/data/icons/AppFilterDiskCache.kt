package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.data.icons.resolve.IconPackCatalog
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException

internal class AppFilterDiskCache(private val directory: File) {
    fun read(packageName: String, stamp: String): IconPackCatalog? {
        val file = fileOf(packageName)
        if (!file.isFile) return null
        return try {
            DataInputStream(file.inputStream().buffered()).use { input -> input.readCatalog(packageName, stamp) }
        } catch (_: IOException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    fun write(catalog: IconPackCatalog) {
        try {
            directory.mkdirs()
            val temporary = File(directory, "${catalog.packageName}$TEMPORARY_SUFFIX")
            DataOutputStream(temporary.outputStream().buffered()).use { output -> output.writeCatalog(catalog) }
            if (!temporary.renameTo(fileOf(catalog.packageName))) temporary.delete()
        } catch (_: IOException) {
            fileOf(catalog.packageName).delete()
        }
    }

    fun keepOnly(packageNames: Set<String>) {
        directory.listFiles()?.forEach { file ->
            if (file.name.removeSuffix(SUFFIX) !in packageNames) file.delete()
        }
    }

    private fun fileOf(packageName: String) = File(directory, "$packageName$SUFFIX")

    private fun DataInputStream.readCatalog(packageName: String, stamp: String): IconPackCatalog? {
        if (readInt() != FORMAT_VERSION || readUTF() != stamp) return null
        val readable = readBoolean()
        val themed = readBoolean()
        val items = List(readCount()) { IconPackCatalog.Item(component = readUTF(), drawable = readUTF()) }
        val calendars = List(readCount()) { IconPackCatalog.Calendar(component = readUTF(), prefix = readUTF()) }
        val drawableNames = List(readCount()) { readUTF() }.toSet()
        return IconPackCatalog(
            packageName = packageName,
            items = items,
            calendars = calendars,
            drawableNames = drawableNames,
            installed = true,
            readable = readable,
            themed = themed,
            stamp = stamp,
        )
    }

    private fun DataInputStream.readCount(): Int = readInt().also { require(it in 0..MAX_ENTRIES) }

    private fun DataOutputStream.writeCatalog(catalog: IconPackCatalog) {
        writeInt(FORMAT_VERSION)
        writeUTF(catalog.stamp)
        writeBoolean(catalog.readable)
        writeBoolean(catalog.themed)
        writeInt(catalog.items.size)
        catalog.items.forEach { item ->
            writeUTF(item.component)
            writeUTF(item.drawable)
        }
        writeInt(catalog.calendars.size)
        catalog.calendars.forEach { calendar ->
            writeUTF(calendar.component)
            writeUTF(calendar.prefix)
        }
        writeInt(catalog.drawableNames.size)
        catalog.drawableNames.forEach(::writeUTF)
    }

    companion object {
        const val DIRECTORY_NAME = "icon_pack_filters"
        private const val SUFFIX = ".filter"
        private const val TEMPORARY_SUFFIX = ".filter.tmp"
        private const val FORMAT_VERSION = 1
        private const val MAX_ENTRIES = 200_000
    }
}
