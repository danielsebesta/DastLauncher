package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette

// Keys read `icon/<profile serial>/<package>/<activity>/...`, so one profile or one package can be found by its prefix
// and the same package in two profiles never shares an entry. The serial is the profile's identity, never a user id.
private const val ROOT = "icon"
private const val SEPARATOR = '/'
private const val PACKAGE_SEGMENT = 2

internal fun profileKeyPrefix(profileSerial: Long): String = "$ROOT$SEPARATOR$profileSerial$SEPARATOR"

private fun entryKeyPrefix(id: AppEntryId): String =
    profileKeyPrefix(id.profileSerial) + id.packageName + SEPARATOR + id.activityName + SEPARATOR

internal fun IconRequest.cacheKey(): String =
    entryKeyPrefix(id) +
        "$mask$SEPARATOR$style$SEPARATOR$sizePx$SEPARATOR$appIconShape$SEPARATOR${glyphTintPalette.cacheSegment()}"

private fun IconGlyphTintPalette.cacheSegment(): String =
    listOf(onPrimaryContainer, onSecondaryContainer, onTertiaryContainer, onSurfaceVariant).joinToString("-")

internal fun kindCacheKey(id: AppEntryId, style: IconStyle): String = entryKeyPrefix(id) + style

internal fun String.isKeyOfEntry(id: AppEntryId): Boolean = startsWith(entryKeyPrefix(id))

internal fun String.isKeyOfProfile(profileSerial: Long): Boolean = startsWith(profileKeyPrefix(profileSerial))

internal fun String.isKeyOfPackage(packageName: String): Boolean =
    split(SEPARATOR).getOrNull(PACKAGE_SEGMENT) == packageName
