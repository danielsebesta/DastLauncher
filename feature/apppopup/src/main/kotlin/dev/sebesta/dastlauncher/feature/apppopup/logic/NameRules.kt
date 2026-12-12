package dev.sebesta.dastlauncher.feature.apppopup.logic

/** Trimmed, then cut to [maxLength]. An empty result means the name is cleared. */
internal fun normaliseName(raw: String, maxLength: Int): String = raw.trim().take(maxLength)

/** An empty app or shortcut name restores the system label. */
internal fun commitAppName(raw: String): NameCommit {
    val name = normaliseName(raw, PopupMetrics.MAX_NAME_LENGTH)
    return if (name.isEmpty()) NameCommit.Reset else NameCommit.Rename(name)
}

/** A folder name cannot be empty. */
internal fun commitFolderName(raw: String): String? =
    normaliseName(raw, PopupMetrics.MAX_FOLDER_NAME_LENGTH).ifEmpty { null }
