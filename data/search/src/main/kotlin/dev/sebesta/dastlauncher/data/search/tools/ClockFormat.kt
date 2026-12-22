package dev.sebesta.dastlauncher.data.search.tools

import android.content.Context
import android.text.format.DateFormat
import java.time.format.DateTimeFormatter

internal fun Context.currentClockFormat(): () -> DateTimeFormatter = {
    val locale = resources.configuration.locales[0]
    val skeleton = if (DateFormat.is24HourFormat(this)) "Hm" else "hm"
    DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale)
}
