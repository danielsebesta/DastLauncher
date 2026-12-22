package dev.sebesta.dastlauncher.data.usage

import java.time.Instant
import java.time.ZoneId

internal interface UsageStatsReader {
    fun hasAccess(): Boolean

    fun foregroundMillisToday(packageName: String): Long?

    fun foregroundMillisSince(startMillis: Long): Map<String, Long> = emptyMap()
}

internal fun dayStartMillis(nowMillis: Long, zone: ZoneId): Long =
    Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate().atStartOfDay(zone).toInstant().toEpochMilli()
