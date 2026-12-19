package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.AppRename
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupDocument
import dev.sebesta.dastlauncher.data.backup.BackupFolder
import dev.sebesta.dastlauncher.data.backup.Favourite
import dev.sebesta.dastlauncher.data.backup.HiddenApp
import dev.sebesta.dastlauncher.data.backup.IconChoice
import dev.sebesta.dastlauncher.data.backup.PopupContentOverride
import dev.sebesta.dastlauncher.data.backup.UsageRecord
import dev.sebesta.dastlauncher.data.backup.WebSearchChoice
import dev.sebesta.dastlauncher.data.backup.WebSearchEngine
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement

internal fun encodeBackup(document: BackupDocument): String {
    // Writing a newer document back out would silently drop its unknown fields and
    // pretend the result is the current format version.
    require(document.formatVersion == BackupCodec.FORMAT_VERSION) {
        "Only format version ${BackupCodec.FORMAT_VERSION} can be written"
    }
    return writeJson(documentNode(document))
}

private fun documentNode(document: BackupDocument): JsonValue.Obj {
    val fields = linkedMapOf<String, JsonValue>()
    fields["formatName"] = JsonValue.Str(BackupCodec.FORMAT_NAME)
    fields["formatVersion"] = JsonValue.Num(BackupCodec.FORMAT_VERSION.toString())
    fields["appVersion"] = JsonValue.Str(document.appVersion)
    fields["writtenOn"] = JsonValue.Str(document.writtenOn.toString())
    fields["settings"] = settingsNode(document.settings.resolved())
    fields["webSearch"] = webNode(document.webSearch.sanitised())
    fields["favourites"] = jsonArray(document.layout.favourites.map { favouriteNode(it) })
    fields["folders"] = jsonArray(document.layout.folders.map { folderNode(it) })
    fields["renames"] = jsonArray(document.layout.renames.map { renameNode(it) })
    fields["hiddenApps"] = jsonArray(document.layout.hiddenApps.map { hiddenNode(it) })
    fields["popupContent"] = jsonArray(document.layout.popupContent.map { popupContentNode(it) })
    fields["iconChoices"] = jsonArray(document.layout.iconChoices.map { iconNode(it) })
    fields["widgets"] = jsonArray(document.layout.widgets.map { widgetNode(it) })
    // Only a document that carries the section writes it: re-encoding a file from before listed
    // shortcuts must not invent an empty section that would clear the registry on import.
    document.layout.listedShortcuts?.let { listed ->
        fields["listedShortcuts"] = jsonArray(listed.map { listedShortcutNode(it) })
    }
    // Same rule for modes: only a document that carries the section writes it, and the section has
    // no wallpaper or NFC field to leak.
    document.layout.modes?.let { modes ->
        fields["modes"] = jsonArray(modes.map { modeNode(it) })
    }
    val usage = document.usageHistory
    if (usage != null) fields["usageHistory"] = jsonArray(usage.map { usageNode(it) })
    return JsonValue.Obj(fields)
}

private fun settingsNode(settings: dev.sebesta.dastlauncher.data.backup.BackupSettings): JsonValue.Obj {
    val fields = linkedMapOf<String, JsonValue>()
    for (definition in SettingCatalog.definitions) {
        fields[definition.key] = settingJson(definition, settings)
    }
    return JsonValue.Obj(fields)
}

private fun settingJson(
    definition: SettingDef,
    settings: dev.sebesta.dastlauncher.data.backup.BackupSettings,
): JsonValue = when (definition) {
    is FlagDef -> JsonValue.Bool(settings.flags.getValue(definition.key))
    is NumberDef -> JsonValue.Num(settings.numbers.getValue(definition.key).toString())
    is TextDef -> JsonValue.Str(settings.texts.getValue(definition.key))
    is ChoiceDef -> JsonValue.Str(settings.choices.getValue(definition.key))
    is ListDef -> jsonArray(settings.lists.getValue(definition.key).map { JsonValue.Str(it) })
}

private fun webNode(choice: WebSearchChoice): JsonValue.Obj = JsonValue.Obj(
    linkedMapOf(
        "defaultEngineId" to JsonValue.Str(choice.defaultEngineId),
        "engines" to jsonArray(choice.engines.map { engineNode(it) }),
    ),
)

private fun engineNode(engine: WebSearchEngine): JsonValue.Obj {
    val fields = linkedMapOf<String, JsonValue>(
        "id" to JsonValue.Str(engine.id),
        "enabled" to JsonValue.Bool(engine.enabled),
    )
    engine.name?.let { fields["name"] = JsonValue.Str(it) }
    engine.address?.let { fields["address"] = JsonValue.Str(it) }
    return JsonValue.Obj(fields)
}

internal fun jsonArray(values: List<JsonValue>): JsonValue.Arr = JsonValue.Arr(values)
