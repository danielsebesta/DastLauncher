package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.rail.AlphabetRail
import dev.sebesta.dastlauncher.core.ui.rail.RailController
import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.core.ui.rail.RailLayout

@Composable
internal fun HomeRail(
    entries: List<RailEntry>,
    layout: RailLayout,
    controller: RailController,
    committedEntry: Int,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier,
    restVisibility: () -> Float = { 1f },
    keepsBackAway: Boolean = false,
    backdrop: Backdrop = Backdrop.Wallpaper,
) {
    AlphabetRail(
        entries = entries,
        layout = layout,
        controller = controller,
        committedEntry = committedEntry,
        speech = homeRailSpeech(entries, committedEntry, onJump),
        onJump = onJump,
        modifier = modifier,
        stripModifier = Modifier
            .testTag(HomeTestTags.RAIL)
            .then(if (keepsBackAway) Modifier.systemGestureExclusion() else Modifier),
        restVisibility = restVisibility,
        backdrop = backdrop,
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeRailPreview() {
    DastLauncherTheme {
        val preview = rememberRailPreviewState()
        Box(Modifier.fillMaxSize()) {
            HomeRail(
                entries = preview.entries,
                layout = preview.layout,
                controller = preview.controller,
                committedEntry = 3,
                onJump = {},
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeRailLeftHandPreview() {
    DastLauncherTheme {
        val preview = rememberRailPreviewState(thumbSide = ThumbSide.Left, fingerAtEntry = 8)
        Box(Modifier.fillMaxSize()) {
            HomeRail(
                entries = preview.entries,
                layout = preview.layout,
                controller = preview.controller,
                committedEntry = 8,
                onJump = {},
            )
        }
    }
}
