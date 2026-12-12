package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.AppRename
import dev.sebesta.dastlauncher.data.backup.BackupFolder
import dev.sebesta.dastlauncher.data.backup.Favourite
import dev.sebesta.dastlauncher.data.backup.HiddenApp
import dev.sebesta.dastlauncher.data.backup.HiddenLevel
import dev.sebesta.dastlauncher.data.backup.IconChoice
import dev.sebesta.dastlauncher.data.backup.ProfileKind
import dev.sebesta.dastlauncher.data.backup.UsageKind
import dev.sebesta.dastlauncher.data.backup.UsageRecord
import dev.sebesta.dastlauncher.data.backup.WidgetLayout
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement
import dev.sebesta.dastlauncher.data.backup.WidgetSurface

internal sealed interface ItemRead<out T> {
    data class Keep<T>(val value: T) : ItemRead<T>

    data object Drop : ItemRead<Nothing>

    data object Invalid : ItemRead<Nothing>
}

internal data class ParsedList<T>(val valid: Boolean, val values: List<T>)

internal fun <T> readSection(
    obj: JsonValue.Obj,
    key: String,
    readItem: (JsonValue) -> ItemRead<T>,
): ParsedList<T> {
    val missing = key !in obj.fields
    val array = if (missing) null else obj.fields[key] as? JsonValue.Arr
    return when {
        missing -> ParsedList(valid = true, values = emptyList())
        array == null -> ParsedList(valid = false, values = emptyList())
        else -> collectSection(array, readItem)
    }
}

private fun <T> collectSection(array: JsonValue.Arr, readItem: (JsonValue) -> ItemRead<T>): ParsedList<T> {
    val values = mutableListOf<T>()
    var valid = true
    var index = 0
    while (index < array.values.size && valid) {
        when (val item = readItem(array.values[index])) {
            is ItemRead.Keep -> values += item.value
            ItemRead.Drop -> Unit
            ItemRead.Invalid -> valid = false
        }
        index += 1
    }
    val kept = if (valid) values else emptyList()
    return ParsedList(valid, kept)
}

internal sealed interface AppRead {
    data class Public(val reference: AppReference) : AppRead

    data object Private : AppRead

    data object Bad : AppRead
}

internal fun readApp(obj: JsonValue.Obj): AppRead {
    val packageName = obj.string("packageName")?.takeIf { it.isNotBlank() }
    val activityName = obj.string("activityName")?.takeIf { it.isNotBlank() }
    val profile = obj.string("profileKind")
    return when {
        packageName == null || activityName == null || profile == null -> AppRead.Bad

        profile == PRIVATE_PROFILE -> AppRead.Private

        profile == ProfileKind.PERSONAL.wire -> AppRead.Public(
            AppReference(packageName, activityName, ProfileKind.PERSONAL),
        )

        profile == ProfileKind.WORK.wire -> AppRead.Public(
            AppReference(packageName, activityName, ProfileKind.WORK),
        )

        else -> AppRead.Bad
    }
}

internal fun readFavourite(value: JsonValue): ItemRead<Favourite> {
    val obj = value as? JsonValue.Obj
    val app = if (obj == null) AppRead.Bad else readApp(obj)
    val order = obj?.int("order")
    return when {
        obj == null || app is AppRead.Bad || order == null -> ItemRead.Invalid
        app is AppRead.Private -> ItemRead.Drop
        app is AppRead.Public -> ItemRead.Keep(Favourite(app.reference, order))
        else -> ItemRead.Invalid
    }
}

internal fun readFolder(value: JsonValue): ItemRead<BackupFolder> {
    val obj = value as? JsonValue.Obj
    val name = obj?.string("name")?.takeIf { it.isNotBlank() }
    val order = obj?.int("order")
    val items = folderItems(obj)
    return when {
        obj == null || name == null || order == null || items == null -> ItemRead.Invalid
        else -> ItemRead.Keep(BackupFolder(name, order, items))
    }
}

internal fun readRename(value: JsonValue): ItemRead<AppRename> {
    val obj = value as? JsonValue.Obj
    val app = if (obj == null) AppRead.Bad else readApp(obj)
    val label = obj?.string("label")?.takeIf { it.isNotBlank() }
    return when {
        obj == null || app is AppRead.Bad || label == null -> ItemRead.Invalid
        app is AppRead.Private -> ItemRead.Drop
        app is AppRead.Public -> ItemRead.Keep(AppRename(app.reference, label))
        else -> ItemRead.Invalid
    }
}

internal fun readHidden(value: JsonValue): ItemRead<HiddenApp> {
    val obj = value as? JsonValue.Obj
    val app = if (obj == null) AppRead.Bad else readApp(obj)
    val level = hiddenLevel(obj)
    return when {
        obj == null || app is AppRead.Bad || level is HiddenRead.Bad -> ItemRead.Invalid
        app is AppRead.Private || level is HiddenRead.Unknown -> ItemRead.Drop
        app is AppRead.Public && level is HiddenRead.Known -> ItemRead.Keep(HiddenApp(app.reference, level.level))
        else -> ItemRead.Invalid
    }
}

internal fun readIcon(value: JsonValue): ItemRead<IconChoice> {
    val obj = value as? JsonValue.Obj
    val app = if (obj == null) AppRead.Bad else readApp(obj)
    val pack = obj?.string("packPackage")?.takeIf { it.isNotBlank() }
    val iconName = obj?.string("iconName")?.takeIf { it.isNotBlank() }
    return when {
        obj == null || app is AppRead.Bad || pack == null || iconName == null -> ItemRead.Invalid
        app is AppRead.Private -> ItemRead.Drop
        app is AppRead.Public -> ItemRead.Keep(IconChoice(app.reference, pack, iconName))
        else -> ItemRead.Invalid
    }
}

private fun folderItems(obj: JsonValue.Obj?): List<AppReference>? {
    val array = if (obj != null && "items" in obj.fields) obj.fields["items"] as? JsonValue.Arr else null
    val parsed = if (array == null) null else collectSection(array, ::readAppItem)
    return if (parsed != null && parsed.valid) parsed.values else null
}

private fun readAppItem(value: JsonValue): ItemRead<AppReference> {
    val obj = value as? JsonValue.Obj
    val app = if (obj == null) AppRead.Bad else readApp(obj)
    return when (app) {
        AppRead.Bad -> ItemRead.Invalid
        AppRead.Private -> ItemRead.Drop
        is AppRead.Public -> ItemRead.Keep(app.reference)
    }
}

private sealed interface HiddenRead {
    data class Known(val level: HiddenLevel) : HiddenRead

    data object Unknown : HiddenRead

    data object Bad : HiddenRead
}

private fun hiddenLevel(obj: JsonValue.Obj?): HiddenRead {
    val raw = if (obj != null && "level" in obj.fields) obj.string("level") else null
    val missing = obj == null || "level" !in obj.fields || raw == null
    return when {
        missing -> HiddenRead.Bad
        raw == HiddenLevel.SEARCH_ONLY.wire -> HiddenRead.Known(HiddenLevel.SEARCH_ONLY)
        raw == HiddenLevel.NEVER.wire -> HiddenRead.Known(HiddenLevel.NEVER)
        else -> HiddenRead.Unknown
    }
}

private const val PRIVATE_PROFILE: String = "private"
