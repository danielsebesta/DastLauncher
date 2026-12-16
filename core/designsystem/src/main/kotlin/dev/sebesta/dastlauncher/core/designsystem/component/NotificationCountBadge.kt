package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.Badge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import java.text.NumberFormat
import java.util.Locale

/** Formats [count] as an integer in [locale] without grouping, so native digits are shown cleanly. */
internal fun formatNotificationCount(count: Int, locale: Locale): String =
    NumberFormat.getIntegerInstance(locale).apply { isGroupingUsed = false }.format(count)

/**
 * How many notifications an app has. TalkBack reads the sentence rather than the digits, so the marker is the same
 * information whether or not the user sees it.
 *
 * @param count the eligible notifications, already capped at 99.
 * @param exceedsCap true when the app has more than 99, which the marker shows as "99+".
 * @param containerColor a calm tonal pill by default: a count is information, not an error, so it never takes the
 *   alarm red a badge has by default.
 */
@Composable
fun NotificationCountBadge(
    count: Int,
    modifier: Modifier = Modifier,
    exceedsCap: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    val locale = LocalConfiguration.current.locales.get(0)
    val formattedCount = remember(count, locale) { formatNotificationCount(count, locale) }
    val description =
        if (exceedsCap) {
            pluralStringResource(R.plurals.designsystem_notification_count_over_cap, count, formattedCount)
        } else {
            pluralStringResource(R.plurals.designsystem_notification_count, count, count)
        }
    val label =
        if (exceedsCap) {
            stringResource(R.string.designsystem_notification_count_capped, formattedCount)
        } else {
            formattedCount
        }
    Badge(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        containerColor = containerColor,
        contentColor = contentColor,
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
    }
}

@Preview
@Composable
private fun NotificationCountBadgePreview() {
    DastLauncherTheme {
        NotificationCountBadge(count = 3)
    }
}

@Preview
@Composable
private fun NotificationCountBadgeOverCapPreview() {
    DastLauncherTheme {
        NotificationCountBadge(count = 99, exceedsCap = true)
    }
}
