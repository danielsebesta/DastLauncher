package dev.sebesta.dastlauncher.data.icons

import java.io.File

internal fun unwritableFilterCache(): AppFilterDiskCache {
    val fileInsteadOfFolder = File.createTempFile("icon-filters", null).apply { deleteOnExit() }
    return AppFilterDiskCache(File(fileInsteadOfFolder, "cache"))
}
