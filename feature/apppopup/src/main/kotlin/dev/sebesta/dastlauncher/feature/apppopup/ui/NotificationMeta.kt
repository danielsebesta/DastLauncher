package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.text.format.DateUtils
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.RowChronometer
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import kotlinx.coroutines.delay

@Composable
internal fun NotificationMeta(notification: RowNotification, nowMillis: Long, modifier: Modifier = Modifier) {
    val chronometer = notification.chronometer
    when {
        chronometer != null -> TickingTime(chronometer, nowMillis, modifier)
        notification.status.isNotEmpty() -> MetaText(notification.status, notification.status, modifier)
        else -> Age(notification.postedAtMillis, nowMillis, modifier)
    }
}

@Composable
private fun Age(postedAtMillis: Long, nowMillis: Long, modifier: Modifier = Modifier) {
    val spoken = relativeTime(postedAtMillis, nowMillis) ?: stringResource(R.string.apppopup_notification_just_now)
    val short = shortAge(postedAtMillis, nowMillis, LocalLocale.current.platformLocale)
    MetaText(short ?: spoken, spoken, modifier)
}

@Composable
private fun TickingTime(chronometer: RowChronometer, nowMillis: Long, modifier: Modifier = Modifier) {
    val time = chronometerText(chronometer, nowMillis)
    MetaText(time, time, modifier)
}

@Composable
internal fun rememberTickingNow(nowMillis: Long, ticks: Boolean): Long {
    var passedMillis by remember(nowMillis) { mutableLongStateOf(0L) }
    LaunchedEffect(nowMillis, ticks) {
        val start = withFrameMillis { it } - passedMillis
        while (ticks) {
            passedMillis = withFrameMillis { it } - start
            delay(DateUtils.SECOND_IN_MILLIS - passedMillis % DateUtils.SECOND_IN_MILLIS)
        }
    }
    return nowMillis + passedMillis
}

internal fun chronometerText(chronometer: RowChronometer, nowMillis: Long): String {
    val elapsed = nowMillis - chronometer.baseMillis
    val millis = if (chronometer.countsDown) -elapsed else elapsed
    val seconds = Math.floorDiv(millis, DateUtils.SECOND_IN_MILLIS)
    val text = DateUtils.formatElapsedTime(Math.abs(seconds))
    return if (seconds < 0) "\u2212$text" else text
}

@Composable
private fun MetaText(text: String, spoken: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.semantics { contentDescription = spoken },
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Preview
@Composable
private fun NotificationMetaPreview() {
    DastLauncherTheme {
        NotificationMeta(
            notification = RowNotification(
                "a",
                "Timer",
                "",
                0,
                chronometer = RowChronometer(baseMillis = 90_000, countsDown = true),
            ),
            nowMillis = 0,
        )
    }
}
