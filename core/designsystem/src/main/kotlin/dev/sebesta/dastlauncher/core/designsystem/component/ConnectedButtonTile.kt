package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.theme.CornerRadius
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * One tile of [ConnectedButtonGroup]: an optional icon over a centred label, `secondaryContainer` when selected
 * and `surfaceContainerHigh` otherwise, with `selected` and radio-button semantics.
 *
 * While the tile is selected or pressed its corners morph from [corners] to [CornerRadius.ConnectedButtonActive]
 * with the theme's spatial spring, which is a snap under reduced motion.
 */
@Composable
internal fun RowScope.ConnectedButtonTile(
    optionLabel: String,
    isSelected: Boolean,
    enabled: Boolean,
    corners: TileCorners,
    onClick: () -> Unit,
    icon: (@Composable () -> Unit)?,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val baseContentColor = if (isSelected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val contentColor = if (enabled) baseContentColor else baseContentColor.copy(alpha = DISABLED_CONTENT_ALPHA)
    Surface(
        selected = isSelected,
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .heightIn(min = Sizes.ConnectedButtonMinHeight)
            .semantics { role = Role.RadioButton },
        enabled = enabled,
        shape = morphingShape(corners = corners, active = isSelected || pressed),
        color = containerColor,
        contentColor = contentColor,
        interactionSource = interactionSource,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.Small, vertical = Spacing.Small),
            verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier.sizeIn(maxWidth = Sizes.RowIcon, maxHeight = Sizes.RowIcon),
                    contentAlignment = Alignment.Center,
                ) {
                    icon()
                }
            }
            Text(
                text = optionLabel,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = LABEL_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun morphingShape(corners: TileCorners, active: Boolean): RoundedCornerShape {
    val spec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
    val target = if (active) TileCorners.all(CornerRadius.ConnectedButtonActive) else corners
    val topStart by animateDpAsState(target.topStart, spec, label = "topStart")
    val topEnd by animateDpAsState(target.topEnd, spec, label = "topEnd")
    val bottomEnd by animateDpAsState(target.bottomEnd, spec, label = "bottomEnd")
    val bottomStart by animateDpAsState(target.bottomStart, spec, label = "bottomStart")
    return TileCorners(
        topStart = topStart.coerceAtLeast(NO_CORNER),
        topEnd = topEnd.coerceAtLeast(NO_CORNER),
        bottomEnd = bottomEnd.coerceAtLeast(NO_CORNER),
        bottomStart = bottomStart.coerceAtLeast(NO_CORNER),
    ).toShape()
}

/** A label wraps by word onto up to this many lines before it is cut, so a long translation keeps its meaning. */
private const val LABEL_MAX_LINES = 3

/** A spring can overshoot below zero; a corner never can. */
private val NO_CORNER = Dp.Hairline
