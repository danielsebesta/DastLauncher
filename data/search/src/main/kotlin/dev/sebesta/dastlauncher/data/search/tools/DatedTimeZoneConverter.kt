package dev.sebesta.dastlauncher.data.search.tools

import java.time.Clock
import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * The dated half of the time-zone questions [TimeZoneConverter] does not read: a clock time on a named day
 * ("15:00 Tokyo zítra", "15:00 Tokyo tomorrow to Prague", "9:00 London 2026-07-15") and the distance between
 * two zones ("rozdíl Praha Tokio", "time difference Prague Tokyo"). Undated questions stay with
 * [TimeZoneConverter]; this converter is asked after it and answers only what it left.
 *
 * "Zítra"/"tomorrow" and "včera"/"yesterday" are relative to the source place's date, the same day the
 * undated converter would have used, shifted by one. A gap or overlap from a summer-time change resolves
 * the way [ZonedDateTime.of] resolves it, as in the undated converter.
 */
class DatedTimeZoneConverter(
    private val clock: Clock = Clock.systemDefaultZone(),
    private val deviceZone: ZoneId = clock.zone,
) {
    /** Null when [text] is not a dated time-zone question. */
    fun convert(text: String): TimeZoneResult? {
        val echo = text.trim()
        if (echo.isEmpty()) return null
        val match = DATED.matchEntire(ZoneCatalog.fold(echo)) ?: return null
        val time = localTime(match) ?: return null
        val rest = match.groupValues[REST]
        val dayShift = dayShiftOf(rest) ?: return null
        val zones = zonesOf(rest) ?: return null
        val date = dateOf(match, zones.source, dayShift) ?: return null
        val resolved = ZonedDateTime.of(LocalDateTime.of(date, time), zones.source)
        val there = resolved.withZoneSameInstant(zones.target)
        val offset = ChronoUnit.DAYS.between(resolved.toLocalDate(), there.toLocalDate()).toInt()
        return TimeZoneResult(echo, there.toLocalTime().format(CLOCK), offset)
    }

    /** Null when [text] does not ask how far apart two places are. */
    fun difference(text: String): TimeZoneDifferenceResult? {
        val echo = text.trim()
        if (echo.isEmpty()) return null
        val folded = ZoneCatalog.fold(echo)
        val places = DIFFERENCE_PREFIXES.firstNotNullOfOrNull { prefix ->
            folded.removePrefix(prefix).trim().takeIf { folded.startsWith(prefix) }
        } ?: return null
        val (first, second) = splitPlaces(places) ?: return null
        val instant = clock.instant()
        val minutes = (second.rules.getOffset(instant).totalSeconds -
            first.rules.getOffset(instant).totalSeconds) / SECONDS_IN_MINUTE
        return TimeZoneDifferenceResult(echo, minutes)
    }

    /** Two place names side by side or joined by "a"/"and"/"-": every split point is tried, longest first. */
    private fun splitPlaces(places: String): Pair<ZoneId, ZoneId>? {
        val words = places.split(" ").filter { it.isNotEmpty() }
        if (words.size < 2) return null
        for (cut in words.size - 1 downTo 1) {
            val left = words.subList(0, cut).joinToString(" ").trim('-', ',')
            val right = words.subList(cut, words.size).joinToString(" ")
                .removePrefix("a ").removePrefix("and ").trim('-', ',')
            val first = ZoneCatalog.resolve(left)
            val second = ZoneCatalog.resolve(right)
            if (first != null && second != null) return first to second
        }
        return null
    }

    /** The day word in [rest]: +1 tomorrow, -1 yesterday, 0 when an explicit date is present, null neither. */
    private fun dayShiftOf(rest: String): Int? {
        val words = rest.split(" ")
        return when {
            words.any { it in TOMORROW_WORDS } -> 1
            words.any { it in YESTERDAY_WORDS } -> -1
            ISO_DATE.containsMatchIn(rest) -> 0
            else -> null
        }
    }

    private fun dateOf(match: MatchResult, source: ZoneId, dayShift: Int): LocalDate? {
        val explicit = ISO_DATE.find(match.groupValues[REST])?.value
        if (explicit != null) {
            return try {
                LocalDate.parse(explicit)
            } catch (_: DateTimeException) {
                null
            }
        }
        return clock.instant().atZone(source).toLocalDate().plusDays(dayShift.toLong())
    }

    /** [rest] without its day word and date, read the way the undated converter reads place phrases. */
    private fun zonesOf(rest: String): Zones? {
        val places = rest.split(" ")
            .filter { it !in TOMORROW_WORDS && it !in YESTERDAY_WORDS && !ISO_DATE.matches(it) }
            .joinToString(" ")
            .trim()
        if (places.isEmpty()) return null
        return leading(places, TO_WORDS, sourceIsDevice = true)
            ?: leading(places, IN_WORDS, sourceIsDevice = false)
            ?: explicit(places)
            ?: ZoneCatalog.resolve(places)?.let { Zones(it, deviceZone) }
    }

    private fun leading(rest: String, words: List<String>, sourceIsDevice: Boolean): Zones? {
        val word = words.firstOrNull { rest.startsWith("$it ") } ?: return null
        val place = ZoneCatalog.resolve(rest.removePrefix("$word ").trim()) ?: return null
        return if (sourceIsDevice) Zones(deviceZone, place) else Zones(place, deviceZone)
    }

    private fun explicit(rest: String): Zones? {
        for (match in SEPARATOR_WORDS.findAll(rest)) {
            val source = ZoneCatalog.resolve(rest.substring(0, match.range.first).trim())
            val target = ZoneCatalog.resolve(rest.substring(match.range.last + 1).trim())
            if (source != null && target != null) return Zones(source, target)
        }
        return null
    }

    private fun localTime(match: MatchResult): LocalTime? {
        val hour = match.groupValues[HOUR].toIntOrNull() ?: return null
        val minuteText = match.groupValues[MINUTE]
        val minute = if (minuteText.isEmpty()) 0 else minuteText.toIntOrNull() ?: return null
        if (minute !in 0 until MINUTES_IN_HOUR) return null
        val normalized = when (match.groupValues[MERIDIEM]) {
            "" -> hour.takeIf { it in 0..LAST_HOUR }
            "am" -> if (hour == NOON) 0 else hour.takeIf { it in 1..LAST_MERIDIEM_HOUR }
            "pm" -> if (hour == NOON) NOON else hour.takeIf { it in 1..LAST_MERIDIEM_HOUR }?.plus(NOON)
            else -> null
        } ?: return null
        return LocalTime.of(normalized, minute)
    }

    private data class Zones(val source: ZoneId, val target: ZoneId)

    private companion object {
        const val HOUR = 1
        const val MINUTE = 2
        const val MERIDIEM = 3
        const val REST = 4
        const val MINUTES_IN_HOUR = 60
        const val SECONDS_IN_MINUTE = 60
        const val LAST_HOUR = 23
        const val NOON = 12
        const val LAST_MERIDIEM_HOUR = 11
        val CLOCK: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
        val DATED: Regex = Regex("""^(\d{1,2})(?::(\d{2}))?\s*(am|pm)?\s+(\S.*)$""")
        val ISO_DATE: Regex = Regex("""\d{4}-\d{2}-\d{2}""")
        val SEPARATOR_WORDS: Regex = Regex("""(?<=\s)(?:to|in|na|do)(?=\s)""")
        val TO_WORDS = listOf("to", "do")
        val IN_WORDS = listOf("in", "na")
        val TOMORROW_WORDS = setOf("zitra", "tomorrow")
        val YESTERDAY_WORDS = setOf("vcera", "yesterday")
        val DIFFERENCE_PREFIXES = listOf(
            "rozdil ", "casovy rozdil ", "time difference ", "difference between ", "difference ",
        )
    }
}
