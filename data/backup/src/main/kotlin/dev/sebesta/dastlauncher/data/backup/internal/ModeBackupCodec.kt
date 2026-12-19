package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.BackupMode

/*
 * The `modes` backup section. Format stays version 1: the decoder reads
 * named fields only, so an older build ignores this section instead of
 * refusing the file (verified against the current decoder; D11). A file
 * without the section keeps the modes on the phone, exactly like listed
 * shortcuts; a present-but-unreadable section is invalid and also keeps
 * them. Wallpaper references and NFC tag ids have no field here and no
 * field in BackupMode, so they cannot be written at all.
 *
 * Caps mirror the model (16 modes, 512 entries per list, 40-char names)
 * without depending on it; the storage codec re-applies them on import.
 */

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
        ),
    )
}

/**
 * Entries of one list, or null when the list is present but unreadable.
 * A private entry is dropped, never restored; an unknown profile or a
 * malformed entry invalidates the section rather than guessing. A missing
 * list reads as empty: older writers may omit an empty list.
 */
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

/** A partial or out-of-range schedule drops the schedule, never the whole mode. */
private fun readModeSchedule(obj: JsonValue.Obj): ModeScheduleRead? {
    val daysArray = obj.fields["scheduleDays"] as? JsonValue.Arr ?: return null
    val start = obj.int("scheduleStartMinute") ?: return null
    val end = obj.int("scheduleEndMinute") ?: return null
    val days = daysArray.values.map { (it as? JsonValue.Num)?.raw?.toIntOrNull() ?: return null }
    if (days.isEmpty() || days.any { it !in FIRST_WEEKDAY..LAST_WEEKDAY }) return null
    if (start !in 0 until MINUTES_PER_DAY || end !in 0 until MINUTES_PER_DAY) return null
    return ModeScheduleRead(days.distinct().sorted(), start, end)
}

/** Mode names are shown as labels, so bidi-override and control characters are refused, as for other labels. */
private fun String.isSafeModeName(): Boolean =
    isNotBlank() && none { char ->
        char in MODE_BIDI_CONTROLS || (char.isISOControl() && char != '\t' && char != '\n')
    }

private val MODE_BIDI_CONTROLS: Set<Char> = setOf(
    '\u202A', '\u202B', '\u202C', '\u202D', '\u202E',
    '\u2066', '\u2067', '\u2068', '\u2069', '\u200E', '\u200F',
)

internal const val MAX_BACKUP_MODES: Int = 16
private const val MAX_MODE_ENTRIES: Int = 512
private const val MAX_MODE_NAME_LENGTH: Int = 40
private const val MINUTES_PER_DAY: Int = 24 * 60

private const val FIRST_WEEKDAY: Int = 1
private const val LAST_WEEKDAY: Int = 7
