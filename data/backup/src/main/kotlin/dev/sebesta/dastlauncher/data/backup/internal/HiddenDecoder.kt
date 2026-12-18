package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.HiddenApp
import dev.sebesta.dastlauncher.data.backup.HiddenLevel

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
