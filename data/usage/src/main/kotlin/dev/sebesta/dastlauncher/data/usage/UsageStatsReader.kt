package dev.sebesta.dastlauncher.data.usage

import java.time.Instant
import java.time.ZoneId

/** The calls [AndroidScreenTime] makes into the system, so the intent and minute rules can be tested without it. */
internal interface UsageStatsReader {
    /** True when the user granted usage access in system settings. */
    fun hasAccess(): Boolean

    /** The package's foreground millis since local midnight, or null without access or when the read fails. */
    fun foregroundMillisToday(packageName: String): Long?
}

/** Local midnight of [nowMillis] in [zone]: the start of the daily interval the system is queried for. */
internal fun dayStartMillis(nowMillis: Long, zone: ZoneId): Long =
    Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate().atStartOfDay(zone).toInstant().toEpochMilli()
