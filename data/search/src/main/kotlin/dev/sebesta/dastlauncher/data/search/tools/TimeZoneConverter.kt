package dev.sebesta.dastlauncher.data.search.tools

import java.time.Clock
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Turns a clock time or "time in …" into the time in another zone. Uses [java.time] only: the zone rules are the
 * ones the runtime already has, and nothing is fetched.
 *
 * A time with one place ("15:00 Tokyo", "3pm london") is that time today in that place, shown in [deviceZone].
 * "to", "in", "na", "do", `>`, `→` or `=` names the other place ("3pm london to prague", "15:00 UTC to CET").
 * "time in …" and "čas v …" show the current instant there, and the day offset against the device's date.
 */
class TimeZoneConverter(
    private val clock: Clock = Clock.systemDefaultZone(),
    private val deviceZone: ZoneId = clock.zone,
) {
    /** Null when [text] is not a time-zone question. */
    fun convert(text: String): TimeZoneResult? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        val folded = ZoneCatalog.fold(trimmed)
        val place = placeOf(folded)
        if (place != null) {
            val zone = ZoneCatalog.resolve(place) ?: return null
            return converted(clock.instant().atZone(deviceZone), zone, trimmed)
        }
        return clockTime(folded, trimmed)
    }

    private fun placeOf(folded: String): String? =
        PLACE_PREFIXES.firstNotNullOfOrNull { prefix ->
            folded.removePrefix(prefix).trim().takeIf { folded.startsWith(prefix) }
        }

    private fun clockTime(folded: String, echo: String): TimeZoneResult? {
        val match = TIME.matchEntire(folded) ?: return null
        val localTime = localTime(match) ?: return null
        val zones = zonesOf(match.groupValues[REST]) ?: return null
        val date = clock.instant().atZone(zones.source).toLocalDate()
        val resolved = ZonedDateTime.of(LocalDateTime.of(date, localTime), zones.source)
        return converted(resolved, zones.target, echo)
    }

    private fun localTime(match: MatchResult): LocalTime? {
        val hour = match.groupValues[HOUR].toIntOrNull() ?: return null
        val minuteText = match.groupValues[MINUTE]
        val minute = if (minuteText.isEmpty()) 0 else minuteText.toIntOrNull() ?: return null
        if (minute !in 0 until MINUTES_IN_HOUR) return null
        val normalized = normalizeHour(hour, match.groupValues[MERIDIEM]) ?: return null
        return LocalTime.of(normalized, minute)
    }

    private fun normalizeHour(hour: Int, meridiem: String): Int? = when (meridiem) {
        "" -> hour.takeIf { it in 0..LAST_HOUR }

        "am" -> when (hour) {
            NOON -> 0
            in 1..LAST_MERIDIEM_HOUR -> hour
            else -> null
        }

        "pm" -> when (hour) {
            NOON -> NOON
            in 1..LAST_MERIDIEM_HOUR -> hour + NOON
            else -> null
        }

        else -> null
    }

    private fun zonesOf(rest: String): Zones? =
        leading(rest, TO_WORDS, sourceIsDevice = true)
            ?: leading(rest, IN_WORDS, sourceIsDevice = false)
            ?: explicit(rest)
            ?: singleSource(rest)

    /** "to Prague" is the device's time shown there; "in Tokyo" is that time today in Tokyo, shown on the device. */
    private fun leading(rest: String, words: List<String>, sourceIsDevice: Boolean): Zones? {
        val word = words.firstOrNull { rest.startsWith("$it ") } ?: return null
        val place = ZoneCatalog.resolve(rest.removePrefix("$word ").trim()) ?: return null
        return if (sourceIsDevice) Zones(deviceZone, place) else Zones(place, deviceZone)
    }

    private fun explicit(rest: String): Zones? =
        splits(rest).firstNotNullOfOrNull { (left, right) ->
            val source = ZoneCatalog.resolve(left)
            val target = ZoneCatalog.resolve(right)
            if (source != null && target != null) Zones(source, target) else null
        }

    private fun singleSource(rest: String): Zones? {
        val source = ZoneCatalog.resolve(rest) ?: return null
        return Zones(source, deviceZone)
    }

    private fun splits(rest: String): List<Pair<String, String>> {
        val cuts = ArrayList<Pair<String, String>>()
        for ((index, c) in rest.withIndex()) {
            if (c == '>' || c == '=' || c == '\u2192') cuts += rest.substring(0, index) to rest.substring(index + 1)
        }
        for (match in SEPARATOR_WORDS.findAll(rest)) {
            cuts += rest.substring(0, match.range.first) to rest.substring(match.range.last + 1)
        }
        return cuts
    }

    private fun converted(source: ZonedDateTime, target: ZoneId, echo: String): TimeZoneResult {
        val there = source.withZoneSameInstant(target)
        val offset = ChronoUnit.DAYS.between(source.toLocalDate(), there.toLocalDate()).toInt()
        return TimeZoneResult(echo, there.toLocalTime().format(CLOCK), offset)
    }

    private data class Zones(val source: ZoneId, val target: ZoneId)

    private companion object {
        const val HOUR = 1
        const val MINUTE = 2
        const val MERIDIEM = 3
        const val REST = 4
        const val MINUTES_IN_HOUR = 60
        const val LAST_HOUR = 23
        const val NOON = 12
        const val LAST_MERIDIEM_HOUR = 11
        val CLOCK: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
        val TIME: Regex = Regex("""^(\d{1,2})(?::(\d{2}))?\s*(am|pm)?\s+(\S.*)$""")
        val PLACE_PREFIXES = listOf("time in ", "time at ", "cas v ")
        val TO_WORDS = listOf("to", "do")
        val IN_WORDS = listOf("in", "na")
        val SEPARATOR_WORDS = Regex("""(?<=\s)(?:to|in|na|do)(?=\s)""")
    }
}
