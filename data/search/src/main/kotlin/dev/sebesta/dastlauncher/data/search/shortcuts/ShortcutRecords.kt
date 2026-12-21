package dev.sebesta.dastlauncher.data.search.shortcuts

import android.content.pm.ShortcutInfo

private val preferredCopy: Comparator<ShortcutInfo> =
    compareBy<ShortcutInfo> { it.isPinned || it.isDynamic }.thenBy { it.lastChangedTimestamp }

internal fun List<ShortcutInfo>.toShortcutRecords(): List<ShortcutRecord> =
    groupBy { Triple(it.userHandle, it.`package`, it.id) }
        .values
        .map { copies -> copies.maxWith(preferredCopy) }
        .map { ShortcutRecord(it.id, it.shortLabel?.toString(), it.longLabel?.toString()) }
