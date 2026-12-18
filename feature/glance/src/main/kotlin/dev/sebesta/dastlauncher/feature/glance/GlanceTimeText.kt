package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import android.text.format.DateFormat
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * Writes times and dates the way the device writes them: the user's locale decides the date's shape and the system
 * setting decides between a 12-hour clock and a 24-hour one.
 *
 * A fresh formatter per call, because the locale, the pattern and the time zone can all change between calls.
 */
internal class GlanceTimeText @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    /** The time of day without seconds. */
    fun clockText(millis: Long): String = formatted(if (is24Hour()) CLOCK_24 else CLOCK_12, millis)

    /** Short weekday, day and month, in whichever order the locale writes them. */
    fun dateText(millis: Long): String = formatted(DATE, millis)

    /**
     * Day, month and year in digits and the locale's own separators and order ("17.12.2026", "12/17/2026"), the
     * only date a dot matrix can draw without an alphabet for every script the weekday and month names use.
     */
    fun dateDotsText(millis: Long): String = formatted(DATE_DOTS, millis)

    private fun formatted(skeleton: String, millis: Long): String {
        val locale = locale()
        return SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, skeleton), locale).format(Date(millis))
    }

    private fun locale(): Locale = context.resources.configuration.locales[0]

    private fun is24Hour(): Boolean = DateFormat.is24HourFormat(context)

    private companion object {
        /** The device's own 24-hour and 12-hour shapes. */
        const val CLOCK_24 = "Hm"
        const val CLOCK_12 = "hm"
        const val DATE = "EEE d MMM"
        const val DATE_DOTS = "yMd"
    }
}
