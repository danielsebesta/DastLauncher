package dev.sebesta.dastlauncher.feature.glance.clock

internal class ClockParts private constructor(
    val whole: String,
    val hours: String,
    val minutes: String?,
) {
    val hourDigits: List<String> get() = digitsOf(hours)

    val minuteDigits: List<String> get() = digitsOf(minutes.orEmpty())

    val digits: List<String> get() = hourDigits + minuteDigits

    val hourValue: Int? get() = numberOrNull(hours)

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

internal fun splitClockLines(clock: String): List<String> {
    val trimmed = clock.trim()
    val runs = DIGIT_RUN.findAll(trimmed).map { it.value }.toList()
    return if (runs.size >= 2) runs.take(2) else listOf(trimmed)
}

private val DIGIT_RUN = Regex("\\p{Nd}+")

private const val LARGEST_CLOCK_NUMBER = 59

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
