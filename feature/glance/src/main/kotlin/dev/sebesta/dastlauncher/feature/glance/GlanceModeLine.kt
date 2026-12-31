package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.ui.rememberClockTime

@Composable
internal fun GlanceModeLine(
    end: GlanceModeEnd,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val time = rememberClockTime(end.endsAtMillis)
    GlanceItem(
        text = stringResource(R.string.glance_mode_until, end.name, time),
        tap = glanceTap(stringResource(R.string.glance_action_change_mode), onClick, onLongClick),
        modifier = modifier,
        icon = rememberVectorPainter(Icons.Outlined.Layers),
    )
}

@Preview
@Composable
private fun GlanceModeLinePreview() {
    DastLauncherTheme {
        GlanceModeLine(end = GlanceModeEnd("Detox", endsAtMillis = 0), onClick = {}, onLongClick = {})
    }
}
