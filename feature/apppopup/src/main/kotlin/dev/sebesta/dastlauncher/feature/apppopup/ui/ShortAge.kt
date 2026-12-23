package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.icu.text.MeasureFormat
import android.icu.util.Measure
import android.icu.util.MeasureUnit
import android.text.format.DateUtils
import java.util.Locale

internal fun shortAge(postedAtMillis: Long, nowMillis: Long, locale: Locale): String? {
    val age = nowMillis - postedAtMillis
    val (amount, unit) = when {
        age < DateUtils.MINUTE_IN_MILLIS -> return null
        age < DateUtils.HOUR_IN_MILLIS -> age / DateUtils.MINUTE_IN_MILLIS to MeasureUnit.MINUTE
        age < DateUtils.DAY_IN_MILLIS -> age / DateUtils.HOUR_IN_MILLIS to MeasureUnit.HOUR
        else -> age / DateUtils.DAY_IN_MILLIS to MeasureUnit.DAY
    }
    return MeasureFormat.getInstance(
        locale,
        MeasureFormat.FormatWidth.NARROW,
    ).format(Measure(amount, unit)).trimEnd('.')
}
