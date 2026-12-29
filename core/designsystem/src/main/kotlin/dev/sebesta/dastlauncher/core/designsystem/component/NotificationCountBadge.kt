package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Badge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import java.text.NumberFormat
import java.util.Locale

internal fun formatNotificationCount(count: Int, locale: Locale): String =
    NumberFormat.getIntegerInstance(locale).apply { isGroupingUsed = false }.format(count)

@Composable
fun NotificationCountBadge(
    count: Int,
    modifier: Modifier = Modifier,
    exceedsCap: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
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
    val style = MaterialTheme.typography.labelMedium
    val diameter = with(LocalDensity.current) { maxOf(Sizes.NotificationCountMin, style.lineHeight.toDp()) }
    Badge(
        modifier = modifier
            .sizeIn(minWidth = diameter, minHeight = diameter)
            .clearAndSetSemantics { contentDescription = description },
        containerColor = containerColor,
        contentColor = contentColor,
    ) {
        if (DastTheme.reducedMotion) {
            Text(text = label, style = style, fontWeight = FontWeight.Bold, maxLines = 1)
        } else {
            val motion = MaterialTheme.motionScheme
            AnimatedContent(
                targetState = label,
                contentAlignment = Alignment.Center,
                transitionSpec = {
                    val enter = fadeIn(motion.fastEffectsSpec()) +
                        slideInVertically(motion.fastEffectsSpec()) { it / 4 }
                    val exit = fadeOut(motion.fastEffectsSpec()) +
                        slideOutVertically(motion.fastEffectsSpec()) { -it / 4 }
                    (enter togetherWith exit).using(SizeTransform { _, _ -> motion.fastEffectsSpec() })
                },
                label = "Notification count",
            ) { value ->
                Text(text = value, style = style, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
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
