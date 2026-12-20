package dev.sebesta.dastlauncher.feature.glance.summary

import android.content.Context
import android.icu.text.DisplayContext
import android.icu.text.NumberFormat
import android.icu.text.RelativeDateTimeFormatter
import android.icu.text.RelativeDateTimeFormatter.Direction
import android.icu.text.RelativeDateTimeFormatter.RelativeUnit
import android.icu.text.RelativeDateTimeFormatter.Style
import android.icu.util.ULocale
import dev.sebesta.dastlauncher.feature.glance.R
import kotlin.math.max

internal fun relativeTime(context: Context, postedAtMillis: Long, nowMillis: Long): String {
    val elapsedMillis = max(0L, nowMillis - postedAtMillis)
    if (elapsedMillis < MINUTE_MILLIS) return context.getString(R.string.glance_summary_just_now)
    val (quantity, unit) = when {
        elapsedMillis < HOUR_MILLIS -> elapsedMillis / MINUTE_MILLIS to RelativeUnit.MINUTES
        elapsedMillis < DAY_MILLIS -> elapsedMillis / HOUR_MILLIS to RelativeUnit.HOURS
        elapsedMillis < WEEK_MILLIS -> elapsedMillis / DAY_MILLIS to RelativeUnit.DAYS
        elapsedMillis < MONTH_MILLIS -> elapsedMillis / WEEK_MILLIS to RelativeUnit.WEEKS
        elapsedMillis < YEAR_MILLIS -> elapsedMillis / MONTH_MILLIS to RelativeUnit.MONTHS
        else -> elapsedMillis / YEAR_MILLIS to RelativeUnit.YEARS
    }
    val locale = ULocale.forLocale(context.resources.configuration.locales[0])
    val formatter = RelativeDateTimeFormatter.getInstance(
        locale,
        NumberFormat.getInstance(locale),
        Style.SHORT,
        DisplayContext.CAPITALIZATION_NONE,
    )
    return formatter.format(quantity.toDouble(), Direction.LAST, unit)
}

private const val MINUTE_MILLIS = 60_000L
private const val HOUR_MILLIS = 60 * MINUTE_MILLIS
private const val DAY_MILLIS = 24 * HOUR_MILLIS
private const val WEEK_MILLIS = 7 * DAY_MILLIS
private const val MONTH_MILLIS = 30 * DAY_MILLIS
private const val YEAR_MILLIS = 365 * DAY_MILLIS
