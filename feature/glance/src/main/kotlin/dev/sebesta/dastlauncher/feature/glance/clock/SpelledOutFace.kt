package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.feature.glance.R
import java.util.Locale

/**
 * The time in words, the hours over the minutes: "Fifteen" over "thirty-four". Worded from the numbers on the device's
 * clock, so it follows the 12- or 24-hour setting and never carries an AM/PM marker. A clock whose numbers cannot be
 * worded is drawn as the device wrote it.
 */
@Composable
internal fun SpelledOutFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    val hour = parts.hourValue
    val minute = parts.minuteValue
    if (hour == null || minute == null) {
        DefaultFace(parts, ink, size, modifier)
        return
    }
    val numbers = stringArrayResource(R.array.glance_clock_numbers)
    val hours = stringArrayResource(R.array.glance_clock_hours)
    val minutes = when {
        minute == 0 -> pluralStringResource(R.plurals.glance_clock_hours_zero, hour)
        minute < SINGLE_DIGIT_LIMIT -> stringResource(R.string.glance_clock_minutes_single, numbers[minute])
        else -> numbers[minute]
    }
    val locale = LocalConfiguration.current.locales[0]
    val style = clockTextStyle(size, ClockStep.Medium, ClockWeight.Semibold)
    Column(modifier) {
        ClockText(spelledHourWord(hours, numbers, hour).capitalised(locale), style, ink)
        ClockText(minutes.capitalised(locale), style, ink, color = ink.muted)
    }
}

private const val SINGLE_DIGIT_LIMIT = 10

/**
 * The hour word from [hours] (0–23), falling back to the shared [numbers] word when a locale's hour array is
 * missing or short. The two differ where the hour declines differently from the minute: German "ein Uhr" against
 * minute "eins", Spanish "una en punto" against "uno", feminine and ordinal hour forms elsewhere.
 */
internal fun spelledHourWord(hours: Array<String>, numbers: Array<String>, hour: Int): String =
    hours.getOrNull(hour)?.takeIf { it.isNotBlank() } ?: numbers[hour]

private fun String.capitalised(locale: Locale): String = replaceFirstChar { it.titlecase(locale) }
