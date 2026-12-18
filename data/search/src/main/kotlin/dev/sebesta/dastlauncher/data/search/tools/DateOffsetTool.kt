package dev.sebesta.dastlauncher.data.search.tools

import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import java.time.Clock
import java.time.DateTimeException
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Date questions answered from the device clock only: "za 30 dní", "datum za 2 týdny", "před 3 měsíci",
 * "in 30 days", "2 weeks ago", "30 days from now", and the distance to a named day, "kolik dní do
 * 24. 12. 2026", "days until 2026-12-24", "kolik dní od 1. 1. 2026".
 *
 * A bare "zítra" / "tomorrow" is deliberately not answered: it is as likely the start of an alarm or a
 * calendar entry as a date question, and the action parser owns it there. Offsets are capped at
 * [MAX_YEARS] years so a typed wall of digits cannot overflow the calendar.
 */
class DateOffsetTool(
    private val clock: Clock = Clock.systemDefaultZone(),
    private val deviceZone: ZoneId = clock.zone,
) {
    private val normalizer = TextNormalizer()

    /** Null when [text] is not a date question. */
    fun answer(text: String): DateOffsetResult? {
        val echo = text.trim()
        if (echo.isEmpty() || echo.length > MAX_LENGTH) return null
        val folded = normalizer.foldText(echo).replace(whitespace, " ")
        val today = clock.instant().atZone(deviceZone).toLocalDate()
        return offset(folded, echo, today) ?: distance(folded, echo, today)
    }

    private fun offset(folded: String, echo: String, today: LocalDate): DateOffsetResult? {
        val match = OFFSET.matchEntire(folded) ?: return null
        val amount = match.groupValues[AMOUNT].toLongOrNull()?.takeIf { it in 0..MAX_AMOUNT } ?: return null
        val unit = unitOf(match.groupValues[UNIT]) ?: return null
        val ahead = when {
            match.groupValues[DIRECTION] in AHEAD_WORDS || match.groupValues[SUFFIX] == "from now" -> true
            match.groupValues[DIRECTION] in BEHIND_WORDS || match.groupValues[SUFFIX] == "ago" -> false
            // A bare "30 dní" is a quantity for the converter, not a date question.
            else -> return null
        }
        val signed = if (ahead) amount else -amount
        val date = try {
            when (unit) {
                Unit.Days -> today.plusDays(signed)
                Unit.Weeks -> today.plusWeeks(signed)
                Unit.Months -> today.plusMonths(signed)
                Unit.Years -> today.plusYears(signed)
            }
        } catch (_: DateTimeException) {
            return null
        }
        return DateOffsetResult(echo, date, ChronoUnit.DAYS.between(today, date))
    }

    private fun distance(folded: String, echo: String, today: LocalDate): DateOffsetResult? {
        val match = DISTANCE.matchEntire(folded) ?: return null
        val date = parseDate(match.groupValues[DATE]) ?: return null
        return DateOffsetResult(echo, date, ChronoUnit.DAYS.between(today, date))
    }

    /** `2026-12-24` or the Czech `24. 12. 2026` / `24.12.2026`; a yearless date is not guessed. */
    private fun parseDate(text: String): LocalDate? {
        val iso = ISO_DATE.matchEntire(text)
        val czech = CZECH_DATE.matchEntire(text)
        val (year, month, day) = when {
            iso != null -> Triple(iso.groupValues[1], iso.groupValues[2], iso.groupValues[3])
            czech != null -> Triple(czech.groupValues[3], czech.groupValues[2], czech.groupValues[1])
            else -> return null
        }
        return try {
            LocalDate.of(year.toInt(), month.toInt(), day.toInt())
        } catch (_: DateTimeException) {
            null
        } catch (_: NumberFormatException) {
            null
        }
    }

    private enum class Unit { Days, Weeks, Months, Years }

    private fun unitOf(word: String): Unit? = when (word) {
        "den", "dny", "dnu", "dni", "day", "days" -> Unit.Days
        "tyden", "tydny", "tydnu", "week", "weeks" -> Unit.Weeks
        "mesic", "mesice", "mesicu", "month", "months" -> Unit.Months
        "rok", "roky", "let", "year", "years" -> Unit.Years
        else -> null
    }

    private companion object {
        const val MAX_LENGTH = 120
        const val MAX_YEARS = 200L
        const val MAX_AMOUNT = MAX_YEARS * 366
        const val DIRECTION = 1
        const val AMOUNT = 2
        const val UNIT = 3
        const val SUFFIX = 4
        const val DATE = 1
        val whitespace = Regex("""\s+""")
        val AHEAD_WORDS = setOf("za", "in")
        val BEHIND_WORDS = setOf("pred", "before")
        val OFFSET = Regex(
            """^(?:datum |date )?(za|pred|in|before)?\s*(\d{1,6})\s+""" +
                """(den|dny|dnu|dni|day|days|tyden|tydny|tydnu|week|weeks|""" +
                """mesic|mesice|mesicu|month|months|rok|roky|let|year|years)""" +
                """(?:\s+(ago|from now))?$""",
        )
        val DISTANCE = Regex(
            """^(?:kolik (?:dni|dnu) (?:do|od|zbiva do|uplynulo od)|days (?:until|since|to)) """ +
                """(\d{4}-\d{1,2}-\d{1,2}|\d{1,2}\.\s?\d{1,2}\.\s?\d{4})$""",
        )
        val ISO_DATE = Regex("""(\d{4})-(\d{1,2})-(\d{1,2})""")
        val CZECH_DATE = Regex("""(\d{1,2})\.\s?(\d{1,2})\.\s?(\d{4})""")
    }
}
