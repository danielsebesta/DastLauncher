package dev.sebesta.dastlauncher.feature.glance.bluetooth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.glance.GlanceItem
import dev.sebesta.dastlauncher.feature.glance.R
import dev.sebesta.dastlauncher.feature.glance.glanceTap
import dev.sebesta.dastlauncher.feature.glance.percentText

@Composable
internal fun BluetoothGlanceRow(
    device: BluetoothGlanceDevice?,
    onClick: () -> Unit,
    onChoose: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpressiveMotion {
        val spatial: FiniteAnimationSpec<IntSize> = MaterialTheme.motionScheme.defaultSpatialSpec()
        val effects: FiniteAnimationSpec<Float> = MaterialTheme.motionScheme.defaultEffectsSpec()
        AnimatedContent(
            targetState = device,
            modifier = modifier,
            transitionSpec = {
                val fade = fadeIn(effects) togetherWith fadeOut(effects)
                fade.using(SizeTransform(clip = false) { _, _ -> spatial })
            },
            contentKey = { it?.address },
            label = "glance bluetooth",
        ) { current ->
            if (current != null) {
                BluetoothDeviceLine(current, onClick, onChoose, onLongClick)
            }
        }
    }
}

@Composable
private fun BluetoothDeviceLine(
    device: BluetoothGlanceDevice,
    onClick: () -> Unit,
    onChoose: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = device.displayName ?: stringResource(R.string.glance_bluetooth_device)
    val percent = device.batteryPercent
    val chooseLabel = stringResource(R.string.glance_bluetooth_action_choose)
    val choose = CustomAccessibilityAction(chooseLabel) {
        onChoose()
        true
    }
    GlanceItem(
        text = name,
        tap = glanceTap(
            label = stringResource(R.string.glance_action_open_bluetooth),
            onClick = onClick,
            onLongClick = onLongClick,
            moreActions = listOf(choose),
        ),
        modifier = modifier,
        icon = rememberVectorPainter(device.icon.imageVector()),
        ending = percent?.let { percentText(it) },
        description = percent?.let { stringResource(R.string.glance_bluetooth_spoken_battery, name, it) }
            ?: stringResource(R.string.glance_bluetooth_spoken, name),
    )
}

@Composable
internal fun BluetoothAccessLine(onClick: () -> Unit, onLongClick: () -> Unit, modifier: Modifier = Modifier) {
    val text = stringResource(R.string.glance_bluetooth_allow_line)
    GlanceItem(
        text = text,
        tap = glanceTap(label = text, onClick = onClick, onLongClick = onLongClick),
        modifier = modifier,
        icon = rememberVectorPainter(Icons.Outlined.Bluetooth),
    )
}

@Preview
@Composable
private fun BluetoothAccessLinePreview() {
    DastLauncherTheme { BluetoothAccessLine(onClick = {}, onLongClick = {}) }
}
