package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.backup.WebSearchChoice
import dev.sebesta.dastlauncher.data.backup.WebSearchEngine
import dev.sebesta.dastlauncher.data.backup.WebSearchId

internal data class SettingsRead(val settings: BackupSettings, val valid: Boolean)

internal data class WebRead(val choice: WebSearchChoice, val valid: Boolean)

internal fun readSettings(value: JsonValue?): SettingsRead {
    val obj = value as? JsonValue.Obj
    val valid = value == null || obj != null
    val parsed = if (obj == null) BackupSettings() else settingsFrom(obj)
    return SettingsRead(parsed.resolved(), valid)
}

internal fun readWeb(value: JsonValue?): WebRead {
    val obj = value as? JsonValue.Obj
    val parsed = if (obj != null && webShape(obj)) choiceFrom(obj) else null
    val valid = value == null || parsed != null
    val choice = parsed ?: standardWebSearch()
    return WebRead(choice.sanitised(), valid)
}

private fun settingsFrom(obj: JsonValue.Obj): BackupSettings {
    val flags = linkedMapOf<String, Boolean>()
    val numbers = linkedMapOf<String, Int>()
    val texts = linkedMapOf<String, String>()
    val choices = linkedMapOf<String, String>()
    val lists = linkedMapOf<String, List<String>>()
    for ((key, json) in obj.fields) {
        when (val definition = SettingCatalog.definition(key)) {
            is FlagDef -> json.asBool()?.let { flags[key] = it }
            is NumberDef -> json.asInt()?.let { numbers[key] = it }
            is TextDef -> json.asText()?.let { texts[key] = it }
            is ChoiceDef -> json.asText()?.let { choices[key] = it }
            is ListDef -> json.asTextList()?.let { lists[key] = it }
            null -> Unit
        }
    }
    legacyDim(obj)?.let { numbers[SettingKey.LEGACY_WALLPAPER_DIM_PERCENT] = it }
    return BackupSettings(flags, numbers, texts, choices, lists)
}

/**
 * The legacy dim value, if the file carries one: unknown keys are otherwise ignored, but this one is carried
 * through so resolved() can migrate it onto the canonical key. It has no definition, so the encoder never writes
 * it back out.
 */
private fun legacyDim(obj: JsonValue.Obj): Int? =
    obj.fields[SettingKey.LEGACY_WALLPAPER_DIM_PERCENT]?.asInt()

private fun webShape(obj: JsonValue.Obj): Boolean {
    val enginesOk = when (val engines = obj.fields["engines"]) {
        null, is JsonValue.Null -> true
        is JsonValue.Arr -> engines.values.all { it is JsonValue.Obj }
        else -> false
    }
    val defaultOk = when (val defaultId = obj.fields["defaultEngineId"]) {
        null, is JsonValue.Null, is JsonValue.Str -> true
        else -> false
    }
    return enginesOk && defaultOk
}

private fun choiceFrom(obj: JsonValue.Obj): WebSearchChoice {
    val defaultId = (obj.fields["defaultEngineId"] as? JsonValue.Str)?.value ?: WebSearchId.DUCKDUCKGO
    val engines = (obj.fields["engines"] as? JsonValue.Arr)?.values.orEmpty().mapNotNull { readEngine(it) }
    return WebSearchChoice(defaultId, engines)
}

private fun readEngine(value: JsonValue): WebSearchEngine? {
    val obj = value as? JsonValue.Obj
    val id = obj?.string("id")?.takeIf { it.isNotBlank() }
    val nameField = obj?.fields?.get("name")
    val addressField = obj?.fields?.get("address")
    val nameOk = nameField == null || nameField is JsonValue.Str
    val addressOk = addressField == null || addressField is JsonValue.Str
    return when {
        obj == null || id == null -> null
        !nameOk || !addressOk -> null
        else -> WebSearchEngine(id, obj.bool("enabled") ?: false, obj.string("name"), obj.string("address"))
    }
}

private fun JsonValue.asBool(): Boolean? = (this as? JsonValue.Bool)?.value

private fun JsonValue.asInt(): Int? = (this as? JsonValue.Num)?.raw?.toIntOrNull()

private fun JsonValue.asText(): String? = (this as? JsonValue.Str)?.value

private fun JsonValue.asTextList(): List<String>? {
    val array = this as? JsonValue.Arr
    val texts = array?.values?.map { value -> (value as? JsonValue.Str)?.value }
    return if (texts != null && texts.all { it != null }) texts.filterNotNull() else null
}
