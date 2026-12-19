package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.ListedShortcut
import dev.sebesta.dastlauncher.data.backup.ListedShortcutFolder

/**
 * One listed shortcut. A private record is dropped, never kept as personal, the same as every other
 * section: Private Space is never stored, so a file naming it was not written by an export. A record
 * whose optional placements are present but misshapen makes the whole section invalid instead of
 * restoring a registry with a placement silently missing.
 */
internal fun readListedShortcut(value: JsonValue): ItemRead<ListedShortcut> {
    val obj = value as? JsonValue.Obj
    val packageName = obj?.string("packageName")?.takeIf { it.isNotBlank() }
    val shortcutId = obj?.string("shortcutId")?.takeIf { it.isNotBlank() }
    val profile = if (obj == null) ProfileRead.Bad else readProfile(obj)
    val favourite = optionalOrder(obj, "favouriteOrder")
    val folder = listedFolder(obj)
    val label = optionalLabel(obj, "customLabel")
    val complete = obj != null && packageName != null && shortcutId != null &&
        favourite !is OptionalOrder.Bad && folder !is FolderRead.Bad && label !is OptionalLabel.Bad
    return when {
        !complete || profile is ProfileRead.Bad -> ItemRead.Invalid

        profile is ProfileRead.Private -> ItemRead.Drop

        profile is ProfileRead.Public -> ItemRead.Keep(
            ListedShortcut(
                packageName = checkNotNull(packageName),
                shortcutId = checkNotNull(shortcutId),
                profileKind = profile.kind,
                favouriteOrder = (favourite as? OptionalOrder.Value)?.order,
                folder = (folder as? FolderRead.Value)?.folder,
                customLabel = (label as? OptionalLabel.Value)?.label,
            ),
        )

        else -> ItemRead.Invalid
    }
}

private sealed interface OptionalOrder {
    data object Absent : OptionalOrder

    data object Bad : OptionalOrder

    data class Value(val order: Int) : OptionalOrder
}

private fun optionalOrder(obj: JsonValue.Obj?, name: String): OptionalOrder = when {
    obj == null || name !in obj.fields || obj.fields[name] is JsonValue.Null -> OptionalOrder.Absent
    else -> obj.int(name)?.let { OptionalOrder.Value(it.coerceAtLeast(0)) } ?: OptionalOrder.Bad
}

private sealed interface OptionalLabel {
    data object Absent : OptionalLabel

    data object Bad : OptionalLabel

    data class Value(val label: String) : OptionalLabel
}

private fun optionalLabel(obj: JsonValue.Obj?, name: String): OptionalLabel = when {
    obj == null || name !in obj.fields || obj.fields[name] is JsonValue.Null -> OptionalLabel.Absent

    else -> obj.string(name)?.takeIf { it.isSafeLabel() }
        ?.let { OptionalLabel.Value(it.take(MAX_NAME_LENGTH)) } ?: OptionalLabel.Bad
}

private sealed interface FolderRead {
    data object Absent : FolderRead

    data object Bad : FolderRead

    data class Value(val folder: ListedShortcutFolder) : FolderRead
}

private fun listedFolder(obj: JsonValue.Obj?): FolderRead {
    val field = obj?.fields?.get("folder")
    val folder = field as? JsonValue.Obj
    val name = folder?.string("name")?.takeIf { it.isSafeLabel() }
    val order = folder?.int("order")
    val memberOrder = folder?.int("memberOrder")
    return when {
        obj == null || "folder" !in obj.fields || field is JsonValue.Null -> FolderRead.Absent

        folder == null || name == null || order == null || memberOrder == null -> FolderRead.Bad

        else -> FolderRead.Value(
            ListedShortcutFolder(
                name = name.take(MAX_NAME_LENGTH),
                order = order.coerceAtLeast(0),
                memberOrder = memberOrder.coerceAtLeast(0),
            ),
        )
    }
}
