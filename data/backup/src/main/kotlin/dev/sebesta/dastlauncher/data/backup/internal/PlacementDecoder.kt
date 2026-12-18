package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.ProfileKind
import dev.sebesta.dastlauncher.data.backup.WidgetLayout
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement
import dev.sebesta.dastlauncher.data.backup.WidgetSurface

internal fun readWidget(value: JsonValue): ItemRead<WidgetPlacement> = widgetItem(value as? JsonValue.Obj)

internal fun widgetItem(obj: JsonValue.Obj?): ItemRead<WidgetPlacement> {
    val profile = if (obj == null) ProfileRead.Bad else readProfile(obj)
    val placement = if (obj == null || profile !is ProfileRead.Public) null else buildWidget(obj, profile.kind)
    val privateShape = obj != null && buildWidget(obj, ProfileKind.PERSONAL) != null
    return when {
        profile is ProfileRead.Private && placement == null && privateShape -> ItemRead.Drop

        profile is ProfileRead.Public && placement != null -> ItemRead.Keep(placement)

        // A surface this version does not know (a newer file) drops the one widget, like an unknown
        // hidden level, instead of silently landing it on the widget page.
        dropsUnknownSurface(profile, obj) -> ItemRead.Drop

        else -> ItemRead.Invalid
    }
}

/**
 * A file from a newer version that names a surface this build does not know drops that one widget
 * rather than landing it somewhere else. Split out of [widgetItem] to keep the decision chain flat.
 */
private fun dropsUnknownSurface(profile: ProfileRead, obj: JsonValue.Obj?): Boolean =
    profile is ProfileRead.Public && obj != null && unknownSurface(obj) &&
        buildWidget(obj, ProfileKind.PERSONAL, WidgetSurface.WIDGET_PAGE) != null

private fun unknownSurface(obj: JsonValue.Obj): Boolean {
    val raw = obj.string("surface") ?: return false
    return raw != WidgetSurface.HOME_INLINE.wire && raw != WidgetSurface.APP_SHEET.wire &&
        raw != WidgetSurface.WIDGET_PAGE.wire
}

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

private fun buildWidget(
    obj: JsonValue.Obj,
    profile: ProfileKind,
    surfaceOverride: WidgetSurface? = null,
): WidgetPlacement? {
    val providerPackage = obj.string("providerPackage")?.takeIf { it.isNotBlank() }
    val providerClass = obj.string("providerClass")?.takeIf { it.isNotBlank() }
    val surface = surfaceOverride ?: readSurface(obj)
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
                stackOrder = stackOrder.coerceAtLeast(0),
                heightDp = height.coerceIn(0, MAX_WIDGET_HEIGHT_DP),
                savedLabel = label.take(MAX_NAME_LENGTH),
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
        WidgetSurface.HOME_INLINE.wire -> WidgetSurface.HOME_INLINE
        WidgetSurface.APP_SHEET.wire -> WidgetSurface.APP_SHEET
        WidgetSurface.WIDGET_PAGE.wire -> WidgetSurface.WIDGET_PAGE
        else -> null
    }
}

private const val MAX_WIDGET_HEIGHT_DP: Int = 2_000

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
