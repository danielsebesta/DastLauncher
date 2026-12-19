package dev.sebesta.dastlauncher.data.search.tools

import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import java.time.Clock
import java.time.DateTimeException
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

class DateOffsetTool(
    private val clock: Clock = Clock.systemDefaultZone(),
    private val deviceZone: ZoneId = clock.zone,
) {
    private val normalizer = TextNormalizer()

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
        val ahead = isAhead(match.groupValues[DIRECTION], match.groupValues[SUFFIX]) ?: return null
        val date = shift(today, unit, if (ahead) amount else -amount) ?: return null
        return DateOffsetResult(echo, date, ChronoUnit.DAYS.between(today, date))
    }

    private fun shift(today: LocalDate, unit: Unit, amount: Long): LocalDate? = try {
        when (unit) {
            Unit.Days -> today.plusDays(amount)
            Unit.Weeks -> today.plusWeeks(amount)
            Unit.Months -> today.plusMonths(amount)
            Unit.Years -> today.plusYears(amount)
        }
    } catch (_: DateTimeException) {
        null
    }

    private fun isAhead(direction: String, suffix: String): Boolean? = when {
        direction in AHEAD_WORDS || suffix == "from now" -> true
        direction in BEHIND_WORDS || suffix == "ago" -> false
        else -> null
    }

    private fun distance(folded: String, echo: String, today: LocalDate): DateOffsetResult? {
        val match = DISTANCE.matchEntire(folded) ?: return null
        val date = parseDate(match.groupValues[DATE]) ?: return null
        return DateOffsetResult(echo, date, ChronoUnit.DAYS.between(today, date))
    }

    private fun parseDate(text: String): LocalDate? {
        val (year, month, day) = ISO_DATE.matchEntire(text)?.destructured?.let { (y, m, d) -> Triple(y, m, d) }
            ?: CZECH_DATE.matchEntire(text)?.destructured?.let { (d, m, y) -> Triple(y, m, d) }
            ?: return null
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
