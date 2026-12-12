package dev.sebesta.dastlauncher.feature.home.ui

private const val FOLDER_KEY_PREFIX = "folder:"

/** The key a folder row goes by in the bounds registry and the touch arbiter; no app's row id starts with it. */
internal fun folderRowId(folderId: Long): String = "$FOLDER_KEY_PREFIX$folderId"

internal fun String.isFolderKey(): Boolean = startsWith(FOLDER_KEY_PREFIX)

internal fun folderIdOf(key: String): Long? = key.removePrefix(FOLDER_KEY_PREFIX).toLongOrNull()
