package dev.sebesta.dastlauncher.feature.glance.summary

import android.text.format.DateUtils

/** "5 min. ago": the age of a notification at [nowMillis], never negative for a clock that stepped back. */
internal fun relativeTime(postedAtMillis: Long, nowMillis: Long): String = DateUtils.getRelativeTimeSpanString(
    postedAtMillis.coerceAtMost(nowMillis),
    nowMillis,
    DateUtils.MINUTE_IN_MILLIS,
    DateUtils.FORMAT_ABBREV_RELATIVE,
).toString()
