package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import android.text.format.DateFormat
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

internal class GlanceTimeText @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun clockText(millis: Long): String = formatted(if (is24Hour()) CLOCK_24 else CLOCK_12, millis)

    fun dateText(millis: Long): String = formatted(DATE, millis)

    fun dateDotsText(millis: Long): String = formatted(DATE_DOTS, millis)

    private fun formatted(skeleton: String, millis: Long): String {
        val locale = locale()
        return SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, skeleton), locale).format(Date(millis))
    }

    private fun locale(): Locale = context.resources.configuration.locales[0]

    private fun is24Hour(): Boolean = DateFormat.is24HourFormat(context)

    private companion object {
        const val CLOCK_24 = "Hm"
        const val CLOCK_12 = "hm"
        const val DATE = "EEE d MMM"
        const val DATE_DOTS = "yMd"
    }
}
