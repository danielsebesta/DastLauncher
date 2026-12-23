package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.Indication
import androidx.compose.foundation.combinedClickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

internal class GlanceTap(
    val label: String?,
    val onClick: () -> Unit,
    val onLongClick: () -> Unit,
    val actions: List<CustomAccessibilityAction>,
    val shape: Shape,
    val indication: Indication,
)

@Composable
internal fun glanceTap(
    label: String?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    moreActions: List<CustomAccessibilityAction> = emptyList(),
): GlanceTap {
    val haptics = rememberDastHaptics()
    return GlanceTap(
        label = label,
        onClick = {
            if (label != null) haptics.perform(DastHaptic.Snap)
            onClick()
        },
        onLongClick = onLongClick,
        actions = moreActions + menuActions(stringResource(R.string.glance_action_open_menu), onLongClick),
        shape = MaterialTheme.shapes.medium,
        indication = ripple(color = DastTheme.onWallpaperColors.onWallpaper),
    )
}

internal fun Modifier.opens(tap: GlanceTap): Modifier = this
    .clip(tap.shape)
    .combinedClickable(
        interactionSource = null,
        indication = tap.indication,
        onClickLabel = tap.label,
        role = Role.Button,
        onClick = tap.onClick,
        onLongClick = tap.onLongClick,
    )
    .semantics { customActions = tap.actions }
