package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.PopupContentBlock
import dev.sebesta.dastlauncher.data.backup.PopupContentOverride

internal fun readPopupContent(value: JsonValue): ItemRead<PopupContentOverride> {
    val obj = value as? JsonValue.Obj
    val app = if (obj == null) AppRead.Bad else readApp(obj)
    val hidden = popupBlocks(obj)
    return when {
        obj == null || app is AppRead.Bad || hidden is PopupBlocksRead.Bad -> ItemRead.Invalid

        app is AppRead.Private || hidden is PopupBlocksRead.Unknown -> ItemRead.Drop

        app is AppRead.Public && hidden is PopupBlocksRead.Known ->
            ItemRead.Keep(PopupContentOverride(app.reference, hidden.blocks))

        else -> ItemRead.Invalid
    }
}

private sealed interface PopupBlocksRead {
    data class Known(val blocks: Set<PopupContentBlock>) : PopupBlocksRead

    data object Unknown : PopupBlocksRead

    data object Bad : PopupBlocksRead
}

private fun popupBlocks(obj: JsonValue.Obj?): PopupBlocksRead {
    val array = if (obj != null && "hidden" in obj.fields) obj.fields["hidden"] as? JsonValue.Arr else null
    if (obj == null || "hidden" !in obj.fields || array == null) return PopupBlocksRead.Bad
    val blocks = mutableSetOf<PopupContentBlock>()
    for (value in array.values) {
        val wire = (value as? JsonValue.Str)?.value ?: return PopupBlocksRead.Bad
        val block = PopupContentBlock.entries.firstOrNull { it.wire == wire }
            ?: return PopupBlocksRead.Unknown
        blocks += block
    }
    return PopupBlocksRead.Known(blocks)
}
