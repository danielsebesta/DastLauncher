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

/**
 * Unknown keys are ignored and an unknown choice value falls back to its default, as the spec's
 * best-effort reading requires. A known key carrying the wrong JSON type is different: the file is
 * damaged or hand-edited wrongly, so the whole section is invalid and an import skips it instead of
 * silently resetting that one value to its default.
 */
private fun settingsFrom(obj: JsonValue.Obj): SettingsRead {
    val accumulator = SettingsAccumulator()
    for ((key, json) in obj.fields) {
        accumulator.accept(key, json)
    }
    legacyDim(obj)?.let { accumulator.numbers[SettingKey.LEGACY_WALLPAPER_DIM_PERCENT] = it }
    return SettingsRead(accumulator.snapshot(), accumulator.valid)
}

/**
 * Files each key into the map its catalog definition asks for. A known key whose JSON type is wrong
 * invalidates the whole section; a key the catalog does not know is ignored.
 *
 * The maps stay public so [settingsFrom] can carry the legacy dim value through, which resolved()
 * migrates onto the canonical key later.
 */
private class SettingsAccumulator {
    val flags = linkedMapOf<String, Boolean>()
    val numbers = linkedMapOf<String, Int>()
    private val texts = linkedMapOf<String, String>()
    private val choices = linkedMapOf<String, String>()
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

/**
 * The legacy dim value, if the file carries one: unknown keys are otherwise ignored, but this one is carried
 * through so resolved() can migrate it onto the canonical key. It has no definition, so the encoder never writes
 * it back out.
 */
private fun legacyDim(obj: JsonValue.Obj): Int? =
    obj.fields[SettingKey.LEGACY_WALLPAPER_DIM_PERCENT]?.asInt()

private fun JsonValue.asBool(): Boolean? = (this as? JsonValue.Bool)?.value

private fun JsonValue.asInt(): Int? = (this as? JsonValue.Num)?.raw?.toIntOrNull()

private fun JsonValue.asText(): String? = (this as? JsonValue.Str)?.value

private fun JsonValue.asTextList(): List<String>? {
    val array = this as? JsonValue.Arr
    val texts = array?.values?.map { value -> (value as? JsonValue.Str)?.value }
    return if (texts != null && texts.all { it != null }) texts.filterNotNull() else null
}
