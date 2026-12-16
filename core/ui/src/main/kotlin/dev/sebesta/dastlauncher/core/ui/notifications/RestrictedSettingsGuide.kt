package dev.sebesta.dastlauncher.core.ui.notifications

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.ui.R

/**
 * The three-step guide for Android 13+ restricted settings (settings spec rules 21 to 23). Android blocks notification
 * access for apps installed from a file until the user allows it in App info, and DastLauncher cannot skip that.
 *
 * Each step ticks once it has been done, and the host closes the guide when access arrives.
 *
 * @param accessGranted whether the listener is enabled now, which ticks the last step.
 */
@Composable
fun RestrictedSettingsGuide(
    onOpenAccess: () -> Unit,
    onOpenAppInfo: () -> Unit,
    modifier: Modifier = Modifier,
    accessGranted: Boolean = false,
) {
    var openedAccess by rememberSaveable { mutableStateOf(false) }
    var openedAppInfo by rememberSaveable { mutableStateOf(false) }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        Text(
            text = stringResource(R.string.ui_notification_access_restricted_title),
            style = MaterialTheme.typography.titleMedium,
        )
        GuideStep(
            index = 1,
            title = stringResource(R.string.ui_notification_access_step_open),
            body = stringResource(R.string.ui_notification_access_step_open_body),
            done = openedAccess || accessGranted,
            onAction = {
                openedAccess = true
                onOpenAccess()
            },
        )
        GuideStep(
            index = 2,
            title = stringResource(R.string.ui_notification_access_step_info),
            body = stringResource(R.string.ui_notification_access_step_info_body),
            done = openedAppInfo,
            onAction = {
                openedAppInfo = true
                onOpenAppInfo()
            },
        )
        GuideStep(
            index = 3,
            title = stringResource(R.string.ui_notification_access_step_try),
            body = stringResource(R.string.ui_notification_access_step_try_body),
            done = accessGranted,
            onAction = onOpenAccess,
        )
        Text(
            text = stringResource(R.string.ui_notification_access_restricted_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GuideStep(
    index: Int,
    title: String,
    body: String,
    done: Boolean,
    onAction: () -> Unit,
) {
    // The marker is centred on the button's 48 dp line, and the description starts where the button's label does
    // (after the button's own start padding), so number, action and description read as one step.
    val labelInset = ButtonDefaults.TextButtonContentPadding.calculateStartPadding(LocalLayoutDirection.current)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.heightIn(min = Sizes.MinTouchTarget), contentAlignment = Alignment.Center) {
            StepMarker(index = index, done = done)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall)) {
            // The button carries the step's name, so the same words are not read twice.
            TextButton(onClick = onAction, modifier = Modifier.heightIn(min = Sizes.MinTouchTarget)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
            }
            Text(
                text = body,
                modifier = Modifier.padding(start = labelInset),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** The step's number, or a drawn tick once it is done, so the state never depends on colour alone. */
@Composable
private fun StepMarker(index: Int, done: Boolean) {
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val outline = MaterialTheme.colorScheme.outline
    val doneLabel = stringResource(R.string.ui_notification_access_step_done)
    Box(
        modifier = Modifier
            .size(Sizes.RowIcon)
            .clearAndSetSemantics { if (done) contentDescription = doneLabel },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(Sizes.RowIcon)) {
            val radius = size.minDimension / 2
            if (!done) {
                drawCircle(color = outline, radius = radius, style = Stroke(width = Sizes.Stroke.toPx()))
                return@Canvas
            }
            drawCircle(color = accent, radius = radius)
            val tick = Path().apply {
                moveTo(size.width * TICK_START_X, size.height * TICK_START_Y)
                lineTo(size.width * TICK_CORNER_X, size.height * TICK_CORNER_Y)
                lineTo(size.width * TICK_END_X, size.height * TICK_END_Y)
            }
            drawPath(tick, color = onAccent, style = Stroke(width = Sizes.StrokeThick.toPx(), cap = StrokeCap.Round))
        }
        if (!done) {
            Text(text = index.toString(), style = MaterialTheme.typography.labelMedium)
        }
    }
}

private const val TICK_START_X = 0.28f
private const val TICK_START_Y = 0.52f
private const val TICK_CORNER_X = 0.44f
private const val TICK_CORNER_Y = 0.68f
private const val TICK_END_X = 0.72f
private const val TICK_END_Y = 0.34f

@Preview(widthDp = 360)
@Composable
private fun RestrictedSettingsGuidePreview() {
    DastLauncherTheme {
        RestrictedSettingsGuide(onOpenAccess = {}, onOpenAppInfo = {})
    }
}
