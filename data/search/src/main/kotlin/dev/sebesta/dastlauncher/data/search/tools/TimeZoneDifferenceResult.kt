package dev.sebesta.dastlauncher.data.search.tools

/**
 * How far apart two zones are right now: "rozdíl Praha Tokio", "time difference Prague Tokyo".
 *
 * @property echo the text that produced this answer
 * @property minutes signed minutes the second place is ahead of the first at this instant; summer time is
 *   whatever the runtime's zone rules say today, so the same question can answer differently in July
 */
data class TimeZoneDifferenceResult(val echo: String, val minutes: Int)
