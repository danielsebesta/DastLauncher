package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.AppRename
import dev.sebesta.dastlauncher.data.backup.BackupFolder
import dev.sebesta.dastlauncher.data.backup.Favourite
import dev.sebesta.dastlauncher.data.backup.HiddenApp
import dev.sebesta.dastlauncher.data.backup.IconChoice
import dev.sebesta.dastlauncher.data.backup.ListedShortcut
import dev.sebesta.dastlauncher.data.backup.PopupContentBlock
import dev.sebesta.dastlauncher.data.backup.PopupContentOverride
import dev.sebesta.dastlauncher.data.backup.UsageRecord
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement

internal fun favouriteNode(favourite: Favourite): JsonValue.Obj = appNode(
    favourite.app,
    linkedMapOf("order" to JsonValue.Num(favourite.order.toString())),
)

internal fun folderNode(folder: BackupFolder): JsonValue.Obj = JsonValue.Obj(
    linkedMapOf(
        "name" to JsonValue.Str(folder.name),
        "order" to JsonValue.Num(folder.order.toString()),
        "items" to jsonArray(folder.items.map { appNode(it) }),
    ),
)

internal fun renameNode(rename: AppRename): JsonValue.Obj = appNode(
    rename.app,
    linkedMapOf("label" to JsonValue.Str(rename.label)),
)

internal fun hiddenNode(hidden: HiddenApp): JsonValue.Obj = appNode(
    hidden.app,
    linkedMapOf("level" to JsonValue.Str(hidden.level.wire)),
)

internal fun iconNode(choice: IconChoice): JsonValue.Obj {
    val fields = linkedMapOf<String, JsonValue>()
    if (choice.packPackage.isNotBlank() && choice.iconName.isNotBlank()) {
        fields["packPackage"] = JsonValue.Str(choice.packPackage)
        fields["iconName"] = JsonValue.Str(choice.iconName)
    }
    choice.notation?.let { fields["notation"] = JsonValue.Str(it) }
    return appNode(choice.app, fields)
}

internal fun popupContentNode(choice: PopupContentOverride): JsonValue.Obj = appNode(
    choice.app,
    linkedMapOf(
        "hidden" to jsonArray(
            PopupContentBlock.entries.filter { it in choice.hidden }.map { JsonValue.Str(it.wire) },
        ),
    ),
)

internal fun listedShortcutNode(listed: ListedShortcut): JsonValue.Obj {
    val fields = linkedMapOf<String, JsonValue>(
        "packageName" to JsonValue.Str(listed.packageName),
        "shortcutId" to JsonValue.Str(listed.shortcutId),
        "profileKind" to JsonValue.Str(listed.profileKind.wire),
    )
    listed.favouriteOrder?.let { fields["favouriteOrder"] = JsonValue.Num(it.toString()) }
    listed.folder?.let { folder ->
        fields["folder"] = JsonValue.Obj(
            linkedMapOf(
                "name" to JsonValue.Str(folder.name),
                "order" to JsonValue.Num(folder.order.toString()),
                "memberOrder" to JsonValue.Num(folder.memberOrder.toString()),
            ),
        )
    }
    listed.customLabel?.let { fields["customLabel"] = JsonValue.Str(it) }
    return JsonValue.Obj(fields)
}

internal fun widgetNode(widget: WidgetPlacement): JsonValue.Obj {
    val fields = linkedMapOf<String, JsonValue>(
        "providerPackage" to JsonValue.Str(widget.providerPackage),
        "providerClass" to JsonValue.Str(widget.providerClass),
        "profileKind" to JsonValue.Str(widget.profileKind.wire),
        "surface" to JsonValue.Str(widget.layout.surface.wire),
    )
    widget.layout.hostAppKey?.let { fields["hostAppKey"] = JsonValue.Str(it) }
    widget.layout.stackId?.let { fields["stackId"] = JsonValue.Str(it) }
    fields["stackOrder"] = JsonValue.Num(widget.layout.stackOrder.toString())
    fields["heightDp"] = JsonValue.Num(widget.layout.heightDp.toString())
    fields["savedLabel"] = JsonValue.Str(widget.layout.savedLabel)
    fields["fullWidth"] = JsonValue.Bool(widget.layout.fullWidth)
    fields["sortOrder"] = JsonValue.Num(widget.layout.sortOrder.toString())
    fields["fillsScreen"] = JsonValue.Bool(widget.layout.fillsScreen)
    fields["replacesClock"] = JsonValue.Bool(widget.layout.replacesClock && !widget.layout.fillsScreen)
    return JsonValue.Obj(fields)
}

internal fun usageNode(record: UsageRecord): JsonValue.Obj = JsonValue.Obj(
    linkedMapOf(
        "kind" to JsonValue.Str(record.kind.wire),
        "key" to JsonValue.Str(record.key),
        "profileKind" to JsonValue.Str(record.profileKind.wire),
        "score" to JsonValue.Num(record.score.toString()),
        "lastUsedEpochMillis" to JsonValue.Num(record.lastUsedEpochMillis.toString()),
    ),
)

private fun appNode(app: AppReference, extra: Map<String, JsonValue> = emptyMap()): JsonValue.Obj {
    val fields = linkedMapOf<String, JsonValue>(
        "packageName" to JsonValue.Str(app.packageName),
        "activityName" to JsonValue.Str(app.activityName),
        "profileKind" to JsonValue.Str(app.profileKind.wire),
    )
    fields.putAll(extra)
    return JsonValue.Obj(fields)
}
