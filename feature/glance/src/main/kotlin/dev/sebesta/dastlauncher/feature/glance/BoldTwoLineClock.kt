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
import androidx.compose.ui.semantics.customActions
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
internal fun BoldTwoLineClock(
    clock: String,
    action: GlanceTapAction,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val parts = splitClockLines(clock)
    val actionLabel = tapActionLabel(action)
    val menuLabel = stringResource(R.string.glance_action_open_menu)
    Column(
        modifier = Modifier
            .combinedClickable(
                onClickLabel = actionLabel,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = clock
                customActions = menuActions(menuLabel, onLongClick)
            }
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
 * Hours on the first line and minutes on the second, never an AM/PM marker: a marker on the second line would make it
 * wider than the first. The clock is the device's own text, so the hours and the minutes are its first two runs of
 * digits whatever sits around them: a marker before the time (Korean "오후 8:50"), after it ("8:50 PM"), and a ':' or
 * '.' (Finnish "15.34") between them. A clock without two such runs stays whole. The accessibility description keeps
 * the full clock, marker included.
 */
internal fun splitClockLines(clock: String): List<String> {
    val trimmed = clock.trim()
    val runs = DIGIT_RUN.findAll(trimmed).map { it.value }.toList()
    return if (runs.size >= 2) runs.take(2) else listOf(trimmed)
}

private val DIGIT_RUN = Regex("\\p{Nd}+")

@Preview
@Composable
private fun BoldTwoLineClockPreview() {
    DastLauncherTheme {
        BoldTwoLineClock(clock = "15:34", action = GlanceTapAction.ClockDefault, onClick = {}, onLongClick = {})
    }
}
