package dev.sebesta.dastlauncher.data.search.tools

import java.time.LocalDate

/**
 * The answer to a date question: "za 30 dní", "2 weeks ago", "kolik dní do 24. 12. 2026".
 *
 * @property echo the text that produced this answer, shown above the date the way a calculation echoes its
 *   expression
 * @property date the resulting date; for a "days until/since" question it is the date asked about
 * @property dayOffset signed days from today to [date]: positive ahead, negative behind, 0 today. The screen
 *   phrases it ("za 30 dní", "před 14 dny", "dnes") in the user's language; this type carries no wording.
 */
data class DateOffsetResult(val echo: String, val date: LocalDate, val dayOffset: Long)
