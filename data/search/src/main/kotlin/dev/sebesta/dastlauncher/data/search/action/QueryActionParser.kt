package dev.sebesta.dastlauncher.data.search.action

import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

/**
 * Reads a whole query as one [QueryAction], in Czech or English, accents optional:
 *
 * - alarm: "budík 7:30", "nastav budík na 7.30 práce", "alarm 7am", "wake me at 7", "vzbuď mě v 7:15"
 * - timer: "časovač 10 minut", "timer 1h30m", "odpočet 90 sekund", "timer for 5 minutes pasta"
 * - flashlight: "svítilna", "zapni svítilnu", "vypni baterku", "flashlight on", "torch off"
 * - do not disturb: "nerušit", "zapni nerušit na 2 hodiny", "dnd on for 1 hour", "do not disturb off"
 * - call: "zavolat mamce", "zavolej 777 123 456", "call mum"
 *
 * The verb or noun must lead the query (after an optional "nastav"/"set"/"zapni"/"turn on" style opener):
 * a name that merely contains the word later is a search, not an action. Times and durations are range
 * checked; an impossible one ("budík 25:00", "timer 0 minutes") parses to nothing rather than to a guess.
 * Labels keep the user's own spelling: folding is only for recognising the command words.
 */
object QueryActionParser {
    private val normalizer = TextNormalizer()
    private val whitespace = Regex("""\s+""")

    /** The action [text] asks for, or null when it is an ordinary search. */
    fun parse(text: String): QueryAction? {
        val trimmed = text.trim().replace(whitespace, " ")
        if (trimmed.isEmpty() || trimmed.length > MAX_LENGTH) return null
        val folded = normalizer.foldText(trimmed)
        return alarm(folded, trimmed)
            ?: timer(folded, trimmed)
            ?: flashlight(folded)
            ?: doNotDisturb(folded)
            ?: call(folded, trimmed)
    }

    private fun alarm(folded: String, original: String): QueryAction? {
        val match = ALARM.matchEntire(folded) ?: WAKE.matchEntire(folded) ?: return null
        val time = clockTime(match.groupValues[ALARM_HOUR], match.groupValues[ALARM_MINUTE],
            match.groupValues[ALARM_MERIDIEM]) ?: return null
        return QueryAction.SetAlarm(time.first, time.second, labelOf(original, match, ALARM_LABEL))
    }

    private fun timer(folded: String, original: String): QueryAction? {
        val match = TIMER.matchEntire(folded) ?: return null
        val seconds = durationSeconds(match.groupValues[TIMER_DURATION]) ?: return null
        if (seconds !in 1..MAX_TIMER_SECONDS) return null
        return QueryAction.SetTimer(seconds, labelOf(original, match, TIMER_LABEL))
    }

    private fun flashlight(folded: String): QueryAction? {
        val match = FLASHLIGHT.matchEntire(folded) ?: return null
        return QueryAction.Flashlight(switchOf(match.groupValues[1], match.groupValues[2]))
    }

    private fun doNotDisturb(folded: String): QueryAction? {
        val match = DO_NOT_DISTURB.matchEntire(folded) ?: return null
        val minutes = match.groupValues[DND_DURATION].takeIf { it.isNotEmpty() }?.let { duration ->
            val seconds = durationSeconds(duration) ?: return null
            (seconds / SECONDS_IN_MINUTE).toInt().takeIf { it in 1..MAX_DND_MINUTES } ?: return null
        }
        return QueryAction.DoNotDisturb(switchOf(match.groupValues[1], match.groupValues[2]), minutes)
    }

    private fun call(folded: String, original: String): QueryAction? {
        val match = CALL.matchEntire(folded) ?: return null
        // The target is the rest of the original text: a name keeps its accents and case for the contact
        // lookup and for the row the user confirms.
        val verbLength = match.groupValues[1].length
        val target = original.substring(verbLength).trim().trimStart(':', '-').trim()
        if (target.isEmpty() || target.length > MAX_TARGET_LENGTH) return null
        if (target.none { it.isLetterOrDigit() }) return null
        return QueryAction.Call(target)
    }

    /** "zapni"/"on" true, "vypni"/"off" false, the bare noun null. */
    private fun switchOf(opener: String, tail: String): Boolean? = when {
        opener in ON_OPENERS || tail == "on" -> true
        opener in OFF_OPENERS || tail == "off" -> false
        else -> null
    }

    private fun clockTime(hourText: String, minuteText: String, meridiem: String): Pair<Int, Int>? {
        val hour = hourText.toIntOrNull() ?: return null
        val minute = if (minuteText.isEmpty()) 0 else minuteText.toIntOrNull() ?: return null
        if (minute !in 0 until MINUTES_IN_HOUR) return null
        val normalized = when (meridiem) {
            "" -> hour.takeIf { it in 0..LAST_HOUR }
            "am" -> if (hour == NOON) 0 else hour.takeIf { it in 1..LAST_MERIDIEM_HOUR }
            "pm" -> if (hour == NOON) NOON else hour.takeIf { it in 1..LAST_MERIDIEM_HOUR }?.plus(NOON)
            else -> null
        } ?: return null
        return normalized to minute
    }

    /**
     * A duration as "1h30m", "90s", "10 minut", "2 hodiny", "1 hour 30 minutes": one or two amount-unit
     * pairs, Czech and English units, folded. Null when any part is not that shape.
     */
    private fun durationSeconds(text: String): Long? {
        val compact = text.trim()
        if (compact.isEmpty()) return null
        var rest = compact
        var total = 0L
        var parts = 0
        while (rest.isNotEmpty()) {
            val match = DURATION_PART.find(rest)?.takeIf { it.range.first == 0 } ?: return null
            val amount = match.groupValues[1].toLongOrNull() ?: return null
            val unitSeconds = UNIT_SECONDS[match.groupValues[2]] ?: return null
            total += amount * unitSeconds
            if (total > MAX_TIMER_SECONDS) return null
            rest = rest.substring(match.range.last + 1).trim()
            if (++parts > MAX_DURATION_PARTS) return null
        }
        return total
    }

    /** The label group of [match], read back from the original text so its spelling survives folding. */
    private fun labelOf(original: String, match: MatchResult, group: Int): String? {
        val range = match.groups[group]?.range ?: return null
        if (range.isEmpty()) return null
        // Folding preserves length for the Latin text these commands are written in; when it did not
        // (a label in another script), the folded label is still readable and is used as-is.
        val label = if (original.length == match.value.length) {
            original.substring(range.first, range.last + 1)
        } else {
            match.groupValues[group]
        }
        return label.trim().takeIf { it.isNotEmpty() && it.length <= MAX_LABEL_LENGTH }
    }

    private const val MAX_LENGTH = 120
    private const val MAX_LABEL_LENGTH = 60
    private const val MAX_TARGET_LENGTH = 60
    private const val MAX_TIMER_SECONDS = 24L * 60 * 60
    private const val MAX_DND_MINUTES = 24 * 60
    private const val MAX_DURATION_PARTS = 3
    private const val MINUTES_IN_HOUR = 60
    private const val SECONDS_IN_MINUTE = 60L
    private const val LAST_HOUR = 23
    private const val NOON = 12
    private const val LAST_MERIDIEM_HOUR = 11

    private const val ALARM_HOUR = 1
    private const val ALARM_MINUTE = 2
    private const val ALARM_MERIDIEM = 3
    private const val ALARM_LABEL = 4
    private const val TIMER_DURATION = 1
    private const val TIMER_LABEL = 2
    private const val DND_DURATION = 3

    private val ON_OPENERS = setOf("zapni", "zapnout", "turn on", "switch on", "enable")
    private val OFF_OPENERS = setOf("vypni", "vypnout", "turn off", "switch off", "disable")

    private val UNIT_SECONDS = mapOf(
        "s" to 1L, "sekund" to 1L, "sekundy" to 1L, "sekunda" to 1L, "sec" to 1L, "second" to 1L, "seconds" to 1L,
        "m" to 60L, "min" to 60L, "minut" to 60L, "minuty" to 60L, "minuta" to 60L, "minute" to 60L,
        "minutes" to 60L,
        "h" to 3600L, "hod" to 3600L, "hodin" to 3600L, "hodiny" to 3600L, "hodina" to 3600L,
        "hour" to 3600L, "hours" to 3600L,
    )

    private val DURATION_PART = Regex(
        """(\d{1,5})\s*(sekund|sekundy|sekunda|seconds|second|sec|s|minut|minuty|minuta|minutes|minute|min|m|""" +
            """hodin|hodiny|hodina|hours|hour|hod|h)(?![a-z])""",
    )
    private val DURATION =
        """(?:\d{1,5}\s*(?:sekund\w*|seconds?|sec|s|minut\w*|minutes?|min|m|hodin\w*|hours?|hod|h)\s*){1,3}"""

    private val ALARM = Regex(
        """^(?:(?:nastav|set)\s+)?(?:budik|alarm)(?:\s+(?:na|at|for))?\s+""" +
            """(\d{1,2})(?:[:.](\d{2}))?\s*(am|pm)?(?:\s+(.+))?$""",
    )
    private val WAKE = Regex(
        """^(?:vzbud me|wake me(?: up)?)(?:\s+(?:v|ve|at))?\s+""" +
            """(\d{1,2})(?:[:.](\d{2}))?\s*(am|pm)?(?:\s+(.+))?$""",
    )
    private val TIMER = Regex(
        """^(?:(?:nastav|set)\s+)?(?:casovac|timer|odpocet|countdown)(?:\s+(?:na|for))?\s+""" +
            """($DURATION)(?:\s+(.+))?$""",
    )
    private val FLASHLIGHT = Regex(
        """^(zapni|zapnout|vypni|vypnout|turn on|turn off|switch on|switch off)?\s*""" +
            """(?:svitilnu|svitilna|baterku|baterka|flashlight|torch)(?:\s+(on|off))?$""",
    )
    private val DO_NOT_DISTURB = Regex(
        """^(zapni|zapnout|vypni|vypnout|turn on|turn off|switch on|switch off|enable|disable)?\s*""" +
            """(?:nerusit|dnd|do not disturb)(?:\s+(on|off))?""" +
            """(?:\s+(?:na|for)\s+($DURATION))?$""",
    )
    private val CALL = Regex("""^(zavolat|zavolej|zavolejte|call|phone)\s+(.+)$""")
}
