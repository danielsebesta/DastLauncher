package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.Badge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

/**
 * How many notifications an app has. TalkBack reads the sentence rather than the digits, so the marker is the same
 * information whether or not the user sees it.
 *
 * @param count the eligible notifications, already capped at 99.
 * @param exceedsCap true when the app has more than 99, which the marker shows as "99+".
 */
@Composable
fun NotificationCountBadge(
    count: Int,
    modifier: Modifier = Modifier,
    exceedsCap: Boolean = false,
) {
    val description = pluralStringResource(R.plurals.designsystem_notification_count, count, count)
    Badge(modifier = modifier.clearAndSetSemantics { contentDescription = description }) {
        Text(text = if (exceedsCap) "$count+" else count.toString())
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
