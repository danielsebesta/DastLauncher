package dev.sebesta.dastlauncher.feature.glance.summary.digest

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import dev.sebesta.dastlauncher.data.settings.SummaryTime
import java.util.Calendar

/** [time] as the device writes a time of day: 24-hour or with AM/PM, as the user set it. */
@Composable
fun rememberSummaryTimeLabel(time: SummaryTime): String {
    val context = LocalContext.current
    return remember(time, context) { summaryTimeLabel(context, time) }
}

internal fun summaryTimeLabel(context: Context, time: SummaryTime): String {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, time.hour)
        set(Calendar.MINUTE, time.minute)
    }
    return DateFormat.getTimeFormat(context).format(calendar.time)
}
