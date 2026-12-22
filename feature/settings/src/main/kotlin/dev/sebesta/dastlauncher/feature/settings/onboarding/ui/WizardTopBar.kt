package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun WizardTopBar(
    position: Int,
    count: Int,
    onBack: (() -> Unit)?,
    onClose: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack == null) {
            Spacer(Modifier.size(Sizes.MinTouchTarget))
        } else {
            IconButton(onClick = onBack, modifier = Modifier.size(Sizes.MinTouchTarget)) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.wizard_back))
            }
        }
        StepProgress(position, count, Modifier.weight(1f))
        if (onClose == null) {
            Spacer(Modifier.size(Sizes.MinTouchTarget))
        } else {
            IconButton(onClick = onClose, modifier = Modifier.size(Sizes.MinTouchTarget)) {
                Icon(Icons.Outlined.Close, stringResource(R.string.wizard_close))
            }
        }
    }
}

@Composable
private fun StepProgress(position: Int, count: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.wizard_progress, position + 1, count)
    val reached by animateFloatAsState(
        targetValue = position + 1f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "wizard progress",
    )
    val done = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val mirrored = LocalLayoutDirection.current == LayoutDirection.Rtl
    Spacer(
        modifier
            .height(Spacing.Small)
            .semantics {
                contentDescription = description
                progressBarRangeInfo = ProgressBarRangeInfo(position + 1f, 1f..count.toFloat(), count - 2)
            }
            .graphicsLayer { scaleX = if (mirrored) -1f else 1f }
            .drawBehind {
                val gap = Spacing.ExtraSmall.toPx()
                val width = (size.width - gap * (count - 1)) / count
                val corner = CornerRadius(size.height / 2f)
                repeat(count) { step ->
                    val start = Offset(step * (width + gap), 0f)
                    drawRoundRect(track, start, Size(width, size.height), corner)
                    val filled = (reached - step).coerceIn(0f, 1f)
                    if (filled > 0f) drawRoundRect(done, start, Size(width * filled, size.height), corner)
                }
            },
    )
}

@Preview(widthDp = 360)
@Composable
private fun WizardTopBarPreview() {
    DastLauncherTheme { WizardTopBar(position = 2, count = 7, onBack = {}, onClose = {}) }
}
