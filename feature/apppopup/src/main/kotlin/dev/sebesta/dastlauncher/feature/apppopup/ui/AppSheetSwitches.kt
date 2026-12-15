package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroupScope
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.R

/**
 * The per-app switches at the foot of the app sheet (parity M3 and T5): "Music app" marks the package for the
 * headphone suggestion, "Pause before opening" flags it for the usage breaker. Both take effect at once and are
 * left out for the launcher's own entry and for Private Space. Each is one card of its group.
 */
internal fun SegmentedCardGroupScope.appSheetSwitches(
    content: AppSheetContent,
    onEvent: (AppPopupEvent) -> Unit,
) {
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.apppopup_music_app),
            summary = stringResource(R.string.apppopup_music_app_summary),
            checked = content.isMusicApp,
            onCheckedChange = { onEvent(AppPopupEvent.SetMusicApp(it)) },
            icon = rememberVectorPainter(Icons.Outlined.MusicNote),
        )
    }
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.apppopup_pause_before_opening),
            summary = stringResource(R.string.apppopup_pause_before_opening_summary),
            checked = content.pauseBeforeOpening,
            onCheckedChange = { onEvent(AppPopupEvent.SetPauseBeforeOpening(it)) },
            icon = rememberVectorPainter(Icons.Outlined.PauseCircle),
        )
    }
}
