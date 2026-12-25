package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.IconChoice

internal const val ICON_SECTION_KEY: String = "appIcons"

private const val LEGACY_ICON_SECTION_KEY: String = "iconChoices"

internal fun readIconSection(obj: JsonValue.Obj): ParsedList<IconChoice> = if (ICON_SECTION_KEY in obj.fields) {
    readSection(obj, ICON_SECTION_KEY, ::readIcon)
} else {
    readSection(obj, LEGACY_ICON_SECTION_KEY, ::readIcon)
}

internal fun iconSectionMissing(obj: JsonValue.Obj): Boolean =
    ICON_SECTION_KEY !in obj.fields && LEGACY_ICON_SECTION_KEY !in obj.fields

internal fun iconSectionOnlyLegacyEmpty(obj: JsonValue.Obj): Boolean {
    val legacy = obj.fields[LEGACY_ICON_SECTION_KEY] as? JsonValue.Arr
    return ICON_SECTION_KEY !in obj.fields && legacy != null && legacy.values.isEmpty()
}
