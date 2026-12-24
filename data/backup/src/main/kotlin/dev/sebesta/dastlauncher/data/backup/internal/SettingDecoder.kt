package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.backup.WebSearchChoice

internal data class SettingsRead(val settings: BackupSettings, val valid: Boolean)

internal data class WebRead(val choice: WebSearchChoice, val valid: Boolean)

internal fun readSettings(value: JsonValue?): SettingsRead {
    val obj = value as? JsonValue.Obj
    if (obj == null) return SettingsRead(BackupSettings().resolved(), value == null)
    val parsed = settingsFrom(obj)
    return SettingsRead(parsed.settings.resolved(), parsed.valid)
}

private fun settingsFrom(obj: JsonValue.Obj): SettingsRead {
    val accumulator = SettingsAccumulator()
    for ((key, json) in obj.fields) {
        accumulator.accept(key, json)
    }
    legacyDim(obj)?.let { accumulator.numbers[SettingKey.LEGACY_WALLPAPER_DIM_PERCENT] = it }
    legacyRailSize(obj)?.let { accumulator.choices[SettingKey.LEGACY_RAIL_SIZE] = it }
    return SettingsRead(accumulator.snapshot(), accumulator.valid)
}

private class SettingsAccumulator {
    val flags = linkedMapOf<String, Boolean>()
    val numbers = linkedMapOf<String, Int>()
    private val texts = linkedMapOf<String, String>()
    val choices = linkedMapOf<String, String>()
    private val lists = linkedMapOf<String, List<String>>()
    var valid = true
        private set

    fun accept(key: String, json: JsonValue) {
        when (SettingCatalog.definition(key)) {
            is FlagDef -> put(flags, key, json.asBool())
            is NumberDef -> put(numbers, key, json.asInt())
            is TextDef -> put(texts, key, json.asText())
            is ChoiceDef -> put(choices, key, json.asText())
            is ListDef -> put(lists, key, json.asTextList())
            null -> Unit
        }
    }

    fun snapshot(): BackupSettings = BackupSettings(flags, numbers, texts, choices, lists)

    private fun <T> put(target: MutableMap<String, T>, key: String, value: T?) {
        if (value == null) valid = false else target[key] = value
    }
}

private fun legacyDim(obj: JsonValue.Obj): Int? =
    obj.fields[SettingKey.LEGACY_WALLPAPER_DIM_PERCENT]?.asInt()

private fun legacyRailSize(obj: JsonValue.Obj): String? =
    obj.fields[SettingKey.LEGACY_RAIL_SIZE]?.asText()

private fun JsonValue.asBool(): Boolean? = (this as? JsonValue.Bool)?.value

private fun JsonValue.asInt(): Int? = (this as? JsonValue.Num)?.raw?.toIntOrNull()

private fun JsonValue.asText(): String? = (this as? JsonValue.Str)?.value

private fun JsonValue.asTextList(): List<String>? {
    val array = this as? JsonValue.Arr
    val texts = array?.values?.map { value -> (value as? JsonValue.Str)?.value }
    return if (texts != null && texts.all { it != null }) texts.filterNotNull() else null
}
