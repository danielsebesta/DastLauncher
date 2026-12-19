package dev.sebesta.dastlauncher.feature.apppopup.logic

internal fun normaliseName(raw: String, maxLength: Int): String = raw.trim().take(maxLength)

internal fun commitAppName(raw: String): NameCommit {
    val name = normaliseName(raw, PopupMetrics.MAX_NAME_LENGTH)
    return if (name.isEmpty()) NameCommit.Reset else NameCommit.Rename(name)
}

internal fun commitFolderName(raw: String): String? =
    normaliseName(raw, PopupMetrics.MAX_FOLDER_NAME_LENGTH).ifEmpty { null }
