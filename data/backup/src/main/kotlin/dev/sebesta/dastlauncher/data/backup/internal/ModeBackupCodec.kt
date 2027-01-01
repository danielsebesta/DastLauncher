package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.BackupMode

internal fun modeNode(mode: BackupMode): JsonValue.Obj {
    val fields = linkedMapOf<String, JsonValue>(
        "id" to JsonValue.Str(mode.id),
        "name" to JsonValue.Str(mode.name),
        "favourites" to jsonArray(mode.favourites.map { modeAppNode(it) }),
        "hidden" to jsonArray(mode.hidden.map { modeAppNode(it) }),
    )
    val days = mode.scheduleDays
    val start = mode.scheduleStartMinute
    val end = mode.scheduleEndMinute
    if (days != null && start != null && end != null) {
        fields["scheduleDays"] = jsonArray(days.sorted().map { JsonValue.Num(it.toString()) })
        fields["scheduleStartMinute"] = JsonValue.Num(start.toString())
        fields["scheduleEndMinute"] = JsonValue.Num(end.toString())
    }
    mode.background?.let { fields["background"] = JsonValue.Str(it) }
    if (mode.monochrome) fields["monochrome"] = JsonValue.Bool(true)
    if (mode.followsDoNotDisturb) fields["followsDoNotDisturb"] = JsonValue.Bool(true)
    mode.nfcTagId?.let { fields["nfcTagId"] = JsonValue.Str(it) }
    return JsonValue.Obj(fields)
}

private fun modeAppNode(app: AppReference): JsonValue.Obj = JsonValue.Obj(
    linkedMapOf(
        "packageName" to JsonValue.Str(app.packageName),
        "activityName" to JsonValue.Str(app.activityName),
        "profileKind" to JsonValue.Str(app.profileKind.wire),
    ),
)

internal fun readMode(value: JsonValue): ItemRead<BackupMode> {
    val obj = value as? JsonValue.Obj ?: return ItemRead.Invalid
    val id = obj.string("id")?.takeIf { it.isNotBlank() } ?: return ItemRead.Invalid
    val name = obj.string("name")?.takeIf { it.isSafeModeName() } ?: return ItemRead.Invalid
    val favourites = readModeEntries(obj, "favourites") ?: return ItemRead.Invalid
    val hidden = readModeEntries(obj, "hidden") ?: return ItemRead.Invalid
    val schedule = readModeSchedule(obj)
    return ItemRead.Keep(
        BackupMode(
            id = id,
            name = name.trim().take(MAX_MODE_NAME_LENGTH),
            favourites = favourites,
            hidden = hidden,
            scheduleDays = schedule?.days,
            scheduleStartMinute = schedule?.startMinute,
            scheduleEndMinute = schedule?.endMinute,
            followsDoNotDisturb = obj.fields["followsDoNotDisturb"] == JsonValue.Bool(true),
            background = obj.string("background"),
            monochrome = obj.fields["monochrome"] == JsonValue.Bool(true),
            nfcTagId = obj.string("nfcTagId")?.takeIf(NFC_TAG_NUMBER::matches),
        ),
    )
}

private fun readModeEntries(obj: JsonValue.Obj, key: String): List<AppReference>? {
    val raw = obj.fields[key] ?: return emptyList()
    val array = raw as? JsonValue.Arr ?: return null
    if (array.values.size > MAX_MODE_ENTRIES) return null
    val entries = mutableListOf<AppReference>()
    for (item in array.values) {
        val entryObj = item as? JsonValue.Obj ?: return null
        when (val read = readApp(entryObj)) {
            is AppRead.Public -> entries += read.reference
            AppRead.Private -> Unit
            AppRead.Bad -> return null
        }
    }
    return entries.distinct()
}

private data class ModeScheduleRead(val days: List<Int>, val startMinute: Int, val endMinute: Int)

private fun readModeSchedule(obj: JsonValue.Obj): ModeScheduleRead? {
    val daysArray = obj.fields["scheduleDays"] as? JsonValue.Arr ?: return null
    val start = obj.int("scheduleStartMinute") ?: return null
    val end = obj.int("scheduleEndMinute") ?: return null
    val days = daysArray.values.map { (it as? JsonValue.Num)?.raw?.toIntOrNull() ?: return null }
    if (days.isEmpty() || days.any { it !in FIRST_WEEKDAY..LAST_WEEKDAY }) return null
    if (start !in 0 until MINUTES_PER_DAY || end !in 0 until MINUTES_PER_DAY) return null
    return ModeScheduleRead(days.distinct().sorted(), start, end)
}

private fun String.isSafeModeName(): Boolean =
    isNotBlank() && none { char ->
        char in MODE_BIDI_CONTROLS || (char.isISOControl() && char != '\t' && char != '\n')
    }

private val MODE_BIDI_CONTROLS: Set<Char> = setOf(
    '\u202A', '\u202B', '\u202C', '\u202D', '\u202E',
    '\u2066', '\u2067', '\u2068', '\u2069', '\u200E', '\u200F',
)

private val NFC_TAG_NUMBER: Regex = Regex("(?:[0-9a-f]{2}){1,32}")

internal const val MAX_BACKUP_MODES: Int = 16
private const val MAX_MODE_ENTRIES: Int = 512
private const val MAX_MODE_NAME_LENGTH: Int = 40
private const val MINUTES_PER_DAY: Int = 24 * 60

private const val FIRST_WEEKDAY: Int = 1
private const val LAST_WEEKDAY: Int = 7
