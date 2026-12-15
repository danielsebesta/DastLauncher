package dev.sebesta.dastlauncher.feature.glance.clock

/**
 * The device's clock text taken apart: hours, minutes and the text as a whole.
 *
 * The clock is the device's own text, so the hours and the minutes are its first two runs of digits whatever sits
 * around them. A clock without two such runs has no [minutes] and every style draws the whole text instead.
 */
internal class ClockParts private constructor(
    val whole: String,
    val hours: String,
    val minutes: String?,
) {
    /** The hours, one entry per digit. */
    val hourDigits: List<String> get() = digitsOf(hours)

    /** The minutes, one entry per digit. */
    val minuteDigits: List<String> get() = digitsOf(minutes.orEmpty())

    /** Every digit, hours first. */
    val digits: List<String> get() = hourDigits + minuteDigits

    /** The hours as a number, or null when they are not a number a clock can have. */
    val hourValue: Int? get() = numberOrNull(hours)

    /** The minutes as a number, or null when there are none or they are not a number a clock can have. */
    val minuteValue: Int? get() = minutes?.let(::numberOrNull)

    companion object {
        fun of(clock: String): ClockParts {
            val lines = splitClockLines(clock)
            return if (lines.size >= 2) {
                ClockParts(whole = clock.trim(), hours = lines[0], minutes = lines[1])
            } else {
                ClockParts(whole = clock.trim(), hours = clock.trim(), minutes = null)
            }
        }
    }
}

/**
 * Hours on the first line and minutes on the second, never an AM/PM marker: a marker on the second line would make it
 * wider than the first. The clock is the device's own text, so the hours and the minutes are its first two runs of
 * digits whatever sits around them: a marker before the time (Korean "오후 8:50"), after it ("8:50 PM"), and a ':' or
 * '.' (Finnish "15.34") between them. A clock without two such runs stays whole. The accessibility description keeps
 * the full clock, marker included.
 */
internal fun splitClockLines(clock: String): List<String> {
    val trimmed = clock.trim()
    val runs = DIGIT_RUN.findAll(trimmed).map { it.value }.toList()
    return if (runs.size >= 2) runs.take(2) else listOf(trimmed)
}

private val DIGIT_RUN = Regex("\\p{Nd}+")

private const val LARGEST_CLOCK_NUMBER = 59

/** Works for digits of any script, which `toIntOrNull` does not. */
private fun numberOrNull(digits: String): Int? {
    if (digits.isEmpty()) return null
    var value = 0
    for (char in digits) {
        val digit = Character.digit(char, RADIX)
        if (digit < 0) return null
        value = value * RADIX + digit
        if (value > LARGEST_CLOCK_NUMBER) return null
    }
    return value
}

private const val RADIX = 10

private fun digitsOf(text: String): List<String> = text.codePoints().toArray().map { String(Character.toChars(it)) }
