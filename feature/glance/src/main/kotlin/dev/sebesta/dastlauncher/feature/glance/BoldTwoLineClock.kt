package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.theme.glanceBoldClockAutoSize
import dev.sebesta.dastlauncher.core.designsystem.theme.glanceBoldClockTextStyle

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun BoldTwoLineClock(clock: String, onClick: () -> Unit, onLongClick: () -> Unit) {
    val parts = splitClockLines(clock)
    val actionLabel = stringResource(R.string.glance_action_open_clock)
    val menuLabel = stringResource(R.string.glance_action_open_menu)
    Column(
        modifier = Modifier
            .combinedClickable(
                onClickLabel = actionLabel,
                role = Role.Button,
                onClick = onClick,
                onLongClickLabel = menuLabel,
                onLongClick = onLongClick,
            )
            .semantics(mergeDescendants = true) { contentDescription = clock }
            .padding(horizontal = Spacing.Small, vertical = Spacing.ExtraSmall)
            .defaultMinSize(minHeight = Sizes.MinTouchTarget),
    ) {
        Text(
            text = parts.joinToString(separator = "\n"),
            style = DastTheme.onWallpaperColors.shadowed(glanceBoldClockTextStyle()),
            color = DastTheme.onWallpaperColors.onWallpaper,
            maxLines = parts.size,
            autoSize = glanceBoldClockAutoSize(),
        )
    }
}

/**
 * Hours on the first line and the rest on the second. Locales separate hours and minutes with ':' or '.' (Finnish
 * "15.34"), so this splits at the first non-digit after the leading digits; a clock with no such break stays whole.
 */
internal fun splitClockLines(clock: String): List<String> {
    val trimmed = clock.trim()
    val hoursEnd = trimmed.indexOfFirst { !it.isDigit() }
    if (hoursEnd <= 0) return listOf(trimmed)
    val rest = trimmed.substring(hoursEnd + 1).trim()
    return if (rest.isEmpty()) listOf(trimmed) else listOf(trimmed.substring(0, hoursEnd), rest)
}

@Preview
@Composable
private fun BoldTwoLineClockPreview() {
    DastLauncherTheme {
        BoldTwoLineClock(clock = "15:34", onClick = {}, onLongClick = {})
    }
}
