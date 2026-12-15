package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.ProfileKind
import dev.sebesta.dastlauncher.data.backup.UsageKind
import dev.sebesta.dastlauncher.data.backup.UsageRecord
import dev.sebesta.dastlauncher.data.backup.WidgetLayout
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement
import dev.sebesta.dastlauncher.data.backup.WidgetSurface

internal fun readWidget(value: JsonValue): ItemRead<WidgetPlacement> = widgetItem(value as? JsonValue.Obj)

internal fun readUsage(value: JsonValue): ItemRead<UsageRecord> = usageItem(value as? JsonValue.Obj)

internal fun widgetItem(obj: JsonValue.Obj?): ItemRead<WidgetPlacement> {
    val profile = if (obj == null) ProfileRead.Bad else readProfile(obj)
    val placement = if (obj == null || profile !is ProfileRead.Public) null else buildWidget(obj, profile.kind)
    val privateShape = obj != null && buildWidget(obj, ProfileKind.PERSONAL) != null
    return when {
        profile is ProfileRead.Private && placement == null && privateShape -> ItemRead.Drop
        profile is ProfileRead.Public && placement != null -> ItemRead.Keep(placement)
        else -> ItemRead.Invalid
    }
}

internal fun usageItem(obj: JsonValue.Obj?): ItemRead<UsageRecord> {
    val kind = usageKind(obj)
    val key = obj?.string("key")?.takeIf { it.isNotBlank() }
    val profile = if (obj == null) ProfileRead.Bad else readProfile(obj)
    val score = obj?.long("score")
    val lastUsed = obj?.long("lastUsedEpochMillis")
    val numbers = key != null && score != null && lastUsed != null
    val droppable = numbers && kind !is UsageRead.Bad
    val record = keptUsage(profile, kind, key, score, lastUsed)
    return when {
        profile is ProfileRead.Private && droppable -> ItemRead.Drop
        kind is UsageRead.Unknown && droppable -> ItemRead.Drop
        record != null -> ItemRead.Keep(record)
        else -> ItemRead.Invalid
    }
}

private fun keptUsage(
    profile: ProfileRead,
    kind: UsageRead,
    key: String?,
    score: Long?,
    lastUsed: Long?,
): UsageRecord? {
    val publicProfile = profile as? ProfileRead.Public
    val knownKind = kind as? UsageRead.Known
    val values = usageValues(key, score, lastUsed)
    return if (publicProfile != null && knownKind != null && values != null) {
        UsageRecord(knownKind.kind, values.key, publicProfile.kind, values.score, values.lastUsed)
    } else {
        null
    }
}

private fun usageValues(key: String?, score: Long?, lastUsed: Long?): UsageValues? = when {
    key == null || score == null -> null
    lastUsed == null -> null
    else -> UsageValues(key, score, lastUsed)
}

private data class UsageValues(val key: String, val score: Long, val lastUsed: Long)

internal sealed interface ProfileRead {
    data class Public(val kind: ProfileKind) : ProfileRead

    data object Private : ProfileRead

    data object Bad : ProfileRead
}

internal fun readProfile(obj: JsonValue.Obj): ProfileRead = when (obj.string("profileKind")) {
    ProfileKind.PERSONAL.wire -> ProfileRead.Public(ProfileKind.PERSONAL)
    ProfileKind.WORK.wire -> ProfileRead.Public(ProfileKind.WORK)
    "private" -> ProfileRead.Private
    else -> ProfileRead.Bad
}

private fun buildWidget(obj: JsonValue.Obj, profile: ProfileKind): WidgetPlacement? {
    val providerPackage = obj.string("providerPackage")?.takeIf { it.isNotBlank() }
    val providerClass = obj.string("providerClass")?.takeIf { it.isNotBlank() }
    val surface = readSurface(obj)
    val host = optionalText(obj, "hostAppKey")
    val stack = optionalText(obj, "stackId")
    val stackOrder = obj.int("stackOrder")
    val height = obj.int("heightDp")
    val label = if ("savedLabel" in obj.fields) obj.string("savedLabel") else null
    val fillsScreen = obj.fillsScreenFlag()
    val complete = providerPackage != null && providerClass != null && surface != null && stackOrder != null &&
        height != null && label != null && host !is OptionalText.Bad && stack !is OptionalText.Bad
    return if (complete) {
        WidgetPlacement(
            providerPackage = providerPackage,
            providerClass = providerClass,
            profileKind = profile,
            layout = WidgetLayout(
                surface = surface,
                hostAppKey = host.textOrNull(),
                stackId = stack.textOrNull(),
                stackOrder = stackOrder,
                heightDp = height,
                savedLabel = label,
                fullWidth = obj.bool("fullWidth") ?: false,
                sortOrder = obj.int("sortOrder")?.coerceAtLeast(0) ?: 0,
                fillsScreen = fillsScreen,
                // The flags are mutually exclusive; a file setting both keeps the stronger one.
                replacesClock = obj.replacesClockFlag() && !fillsScreen,
            ),
        )
    } else {
        null
    }
}

private fun readSurface(obj: JsonValue.Obj): WidgetSurface? {
    val raw = if ("surface" in obj.fields) obj.string("surface") else null
    return when (raw) {
        null -> null
        WidgetSurface.HOME_INLINE.wire -> WidgetSurface.HOME_INLINE
        WidgetSurface.APP_SHEET.wire -> WidgetSurface.APP_SHEET
        else -> WidgetSurface.WIDGET_PAGE
    }
}

private sealed interface OptionalText {
    data object Missing : OptionalText

    data object Bad : OptionalText

    data class Value(val text: String) : OptionalText

    fun textOrNull(): String? = when (this) {
        Missing -> null
        is Value -> text.ifBlank { null }
        Bad -> null
    }
}

private fun optionalText(obj: JsonValue.Obj, name: String): OptionalText {
    val value = obj.fields[name]
    return when {
        value == null || value is JsonValue.Null -> OptionalText.Missing
        value is JsonValue.Str -> OptionalText.Value(value.value)
        else -> OptionalText.Bad
    }
}

private sealed interface UsageRead {
    data class Known(val kind: UsageKind) : UsageRead

    data object Unknown : UsageRead

    data object Bad : UsageRead
}

private fun usageKind(obj: JsonValue.Obj?): UsageRead {
    val raw = if (obj != null && "kind" in obj.fields) obj.string("kind") else null
    val known = UsageKind.entries.firstOrNull { it.wire == raw }
    val missing = obj == null || "kind" !in obj.fields || raw == null
    return when {
        missing -> UsageRead.Bad
        known == null -> UsageRead.Unknown
        else -> UsageRead.Known(known)
    }
}
