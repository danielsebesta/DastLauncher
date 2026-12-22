package dev.sebesta.dastlauncher.feature.glance.bluetooth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.R

@OptIn(ExperimentalFoundationApi::class)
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
            label = "glance bluetooth",
        ) { current ->
            if (current != null) {
                BluetoothDeviceLine(current, onClick, onChoose, onLongClick)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BluetoothDeviceLine(
    device: BluetoothGlanceDevice,
    onClick: () -> Unit,
    onChoose: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val chooseLabel = stringResource(R.string.glance_bluetooth_action_choose)
    val menuLabel = stringResource(R.string.glance_action_open_menu)
    val name = device.displayName ?: stringResource(R.string.glance_bluetooth_device)
    val text = device.batteryPercent?.let {
        stringResource(R.string.glance_bluetooth_with_battery, name, it)
    } ?: name
    val spoken = device.batteryPercent?.let {
        stringResource(R.string.glance_bluetooth_spoken_battery, name, it)
    } ?: stringResource(R.string.glance_bluetooth_spoken, name)
    BluetoothLine(
        icon = device.icon.imageVector(),
        text = text,
        onClickLabel = stringResource(R.string.glance_action_open_bluetooth),
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier
            .semantics {
                contentDescription = spoken
                customActions = listOf(
                    CustomAccessibilityAction(chooseLabel) {
                        onChoose()
                        true
                    },
                    CustomAccessibilityAction(menuLabel) {
                        onLongClick()
                        true
                    },
                )
            },
    )
}

@Composable
internal fun BluetoothAccessLine(onClick: () -> Unit, onLongClick: () -> Unit, modifier: Modifier = Modifier) {
    val menuLabel = stringResource(R.string.glance_action_open_menu)
    BluetoothLine(
        icon = Icons.Outlined.Bluetooth,
        text = stringResource(R.string.glance_bluetooth_allow_line),
        onClickLabel = null,
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier.semantics {
            customActions = listOf(
                CustomAccessibilityAction(menuLabel) {
                    onLongClick()
                    true
                },
            )
        },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BluetoothLine(
    icon: ImageVector,
    text: String,
    onClickLabel: String?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                interactionSource = null,
                indication = ripple(color = DastTheme.onWallpaperColors.onWallpaper),
                onClickLabel = onClickLabel,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .then(modifier)
            .padding(horizontal = Spacing.Small, vertical = Spacing.Small)
            .defaultMinSize(minHeight = Sizes.MinTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DastTheme.onWallpaperColors.onWallpaperVariant,
            modifier = Modifier.size(Sizes.RowIcon),
        )
        Text(
            text = text,
            modifier = Modifier.padding(start = Spacing.Small),
            style = DastTheme.onWallpaperColors.shadowed(MaterialTheme.typography.bodyLarge),
            color = DastTheme.onWallpaperColors.onWallpaperVariant,
            maxLines = 2,
        )
    }
}

@Preview
@Composable
private fun BluetoothAccessLinePreview() {
    DastLauncherTheme { BluetoothAccessLine(onClick = {}, onLongClick = {}) }
}
