package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun RowScope.ConnectedButtonTile(
    optionLabel: String,
    isSelected: Boolean,
    enabled: Boolean,
    kind: ConnectedButtonKind,
    corners: TileCorners,
    onClick: () -> Unit,
    icon: (@Composable () -> Unit)?,
    compact: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.collectIsPressedAsState()
    val colors = tileColors(isSelected = isSelected, enabled = enabled)
    val tileModifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .heightIn(min = if (compact) Sizes.MinTouchTarget else Sizes.ConnectedButtonMinHeight)
        .semantics { role = kind.role() }
    val shape = morphingShape(
        corners = corners,
        compact = compact,
        isSelected = isSelected,
        isPressed = { pressed.value },
    )
    val content: @Composable () -> Unit = {
        if (compact) {
            CompactTileContent(optionLabel = optionLabel, icon = icon)
        } else {
            TileContent(optionLabel = optionLabel, icon = icon)
        }
    }
    when (kind) {
        ConnectedButtonKind.Choice -> Surface(
            selected = isSelected,
            onClick = onClick,
            modifier = tileModifier,
            enabled = enabled,
            shape = shape,
            color = colors.container,
            contentColor = colors.content,
            interactionSource = interactionSource,
            content = content,
        )

        ConnectedButtonKind.Toggle -> Surface(
            checked = isSelected,
            onCheckedChange = { onClick() },
            modifier = tileModifier,
            enabled = enabled,
            shape = shape,
            color = colors.container,
            contentColor = colors.content,
            interactionSource = interactionSource,
            content = content,
        )

        ConnectedButtonKind.Action -> Surface(
            onClick = onClick,
            modifier = tileModifier,
            enabled = enabled,
            shape = shape,
            color = colors.container,
            contentColor = colors.content,
            interactionSource = interactionSource,
            content = content,
        )
    }
}

private class TileColors(val container: Color, val content: Color)

@Composable
private fun tileColors(isSelected: Boolean, enabled: Boolean): TileColors {
    val scheme = MaterialTheme.colorScheme
    val container = if (isSelected) scheme.secondaryContainer else scheme.surfaceContainerHigh
    val content = if (isSelected) scheme.onSecondaryContainer else scheme.onSurfaceVariant
    return TileColors(container, if (enabled) content else content.copy(alpha = DISABLED_CONTENT_ALPHA))
}

@Composable
private fun TileContent(optionLabel: String, icon: (@Composable () -> Unit)?) {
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

@Composable
private fun CompactTileContent(optionLabel: String, icon: (@Composable () -> Unit)?) {
    Row(
        modifier = Modifier.padding(horizontal = Spacing.Medium, vertical = Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier.sizeIn(maxWidth = Sizes.SmallIcon, maxHeight = Sizes.SmallIcon),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
        }
        Text(
            text = optionLabel,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            maxLines = LABEL_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun ConnectedButtonKind.role(): Role = when (this) {
    ConnectedButtonKind.Choice -> Role.RadioButton
    ConnectedButtonKind.Toggle -> Role.Checkbox
    ConnectedButtonKind.Action -> Role.Button
}

@Composable
private fun morphingShape(
    corners: TileCorners,
    compact: Boolean,
    isSelected: Boolean,
    isPressed: () -> Boolean,
): Shape {
    val spec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
    val target = if (isSelected || isPressed()) activeConnectedButtonCorners(corners, compact) else corners
    val topStart = animateDpAsState(target.topStart, spec, label = "topStart")
    val topEnd = animateDpAsState(target.topEnd, spec, label = "topEnd")
    val bottomEnd = animateDpAsState(target.bottomEnd, spec, label = "bottomEnd")
    val bottomStart = animateDpAsState(target.bottomStart, spec, label = "bottomStart")
    return remember(topStart, topEnd, bottomEnd, bottomStart) {
        MorphingTileShape(topStart, topEnd, bottomEnd, bottomStart)
    }
}

internal class MorphingTileShape(
    private val topStart: State<Dp>,
    private val topEnd: State<Dp>,
    private val bottomEnd: State<Dp>,
    private val bottomStart: State<Dp>,
) : Shape {
    internal fun corners(): TileCorners = TileCorners(
        topStart = topStart.value.coerceAtLeast(NO_CORNER),
        topEnd = topEnd.value.coerceAtLeast(NO_CORNER),
        bottomEnd = bottomEnd.value.coerceAtLeast(NO_CORNER),
        bottomStart = bottomStart.value.coerceAtLeast(NO_CORNER),
    )

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        corners().toShape().createOutline(size, layoutDirection, density)
}

private const val LABEL_MAX_LINES = 3

private val NO_CORNER = Dp.Hairline
