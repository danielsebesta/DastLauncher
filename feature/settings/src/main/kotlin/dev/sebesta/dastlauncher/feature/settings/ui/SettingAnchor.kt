package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsInfoRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Durations
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

internal val SearchableSetting.testTag: String get() = "setting:$name"

/**
 * Marks a row as [entry]. When a search result asks for it, the page scrolls to the row and tints it for a moment;
 * with reduced motion both happen at once, without a fade.
 */
@Composable
internal fun SettingAnchor(entry: SearchableSetting, content: @Composable () -> Unit) {
    val highlight = LocalSettingHighlight.current
    val page = LocalSettingsPageScroll.current
    val highlighted = highlight.target == entry
    val reducedMotion = DastTheme.reducedMotion
    var top by remember { mutableStateOf<Float?>(null) }
    val tint by animateColorAsState(
        targetValue = if (highlighted) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
        animationSpec = if (reducedMotion) snap() else MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "setting-highlight",
    )
    if (highlighted) {
        val margin = with(LocalDensity.current) { Spacing.ExtraExtraLarge.toPx() }
        val onShown by rememberUpdatedState(highlight.onShown)
        LaunchedEffect(entry) {
            if (page != null) {
                val rowTop = snapshotFlow { top }.filterNotNull().first()
                page.reveal(rowTop - margin, animate = !reducedMotion)
            }
            delay(Durations.RowHighlight)
            onShown()
        }
    }
    Box(
        modifier = Modifier
            .onGloballyPositioned { top = page?.offsetOf(it) }
            .drawBehind { drawRect(tint) }
            .testTag(entry.testTag),
        propagateMinConstraints = true,
    ) {
        content()
    }
}

@Preview(widthDp = 360)
@Composable
private fun SettingAnchorPreview() {
    DastLauncherTheme {
        SettingAnchor(SearchableSetting.Version) {
            SettingsInfoRow(title = stringResource(SearchableSetting.Version.title), value = "0.1.0")
        }
    }
}
