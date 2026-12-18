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
import dev.sebesta.dastlauncher.core.designsystem.theme.CornerRadius
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * One tile of [ConnectedButtonGroup]: an optional icon over a centred label, `secondaryContainer` when selected
 * and `surfaceContainerHigh` otherwise. Its semantics follow [kind]: radio button with `selected` for a choice,
 * checkbox with `checked` for a toggle, plain button for an action.
 *
 * While the tile is selected or pressed its corners morph from [corners] to [CornerRadius.ConnectedButtonActive]
 * with the theme's spatial spring, which is a snap under reduced motion. The morphing values are read only when
 * the outline is created in the draw phase, so a spring frame redraws the tile instead of recomposing it or
 * rebuilding its shape in composition.
 */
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
    val shape = morphingShape(corners = corners, isSelected = isSelected, isPressed = { pressed.value })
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

/** One line: the icon beside the label, centred, for a compact switch. */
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

/**
 * The tile outline as one stable [Shape] over the four animated corners. The pressed state is read through
 * [isPressed] in this scope alone; the corner states are read in [MorphingTileShape.createOutline], which the
 * surface's background and clip call in the draw phase, so each spring frame invalidates only the draw.
 */
@Composable
private fun morphingShape(corners: TileCorners, isSelected: Boolean, isPressed: () -> Boolean): Shape {
    val spec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
    val target = if (isSelected || isPressed()) TileCorners.all(CornerRadius.ConnectedButtonActive) else corners
    val topStart = animateDpAsState(target.topStart, spec, label = "topStart")
    val topEnd = animateDpAsState(target.topEnd, spec, label = "topEnd")
    val bottomEnd = animateDpAsState(target.bottomEnd, spec, label = "bottomEnd")
    val bottomStart = animateDpAsState(target.bottomStart, spec, label = "bottomStart")
    return remember(topStart, topEnd, bottomEnd, bottomStart) {
        MorphingTileShape(topStart, topEnd, bottomEnd, bottomStart)
    }
}

/** A rounded-corner outline whose radii follow [topStart], [topEnd], [bottomEnd] and [bottomStart] state. */
internal class MorphingTileShape(
    private val topStart: State<Dp>,
    private val topEnd: State<Dp>,
    private val bottomEnd: State<Dp>,
    private val bottomStart: State<Dp>,
) : Shape {
    /** The corners as they stand now; reading them is what subscribes the draw phase to the spring. */
    internal fun corners(): TileCorners = TileCorners(
        topStart = topStart.value.coerceAtLeast(NO_CORNER),
        topEnd = topEnd.value.coerceAtLeast(NO_CORNER),
        bottomEnd = bottomEnd.value.coerceAtLeast(NO_CORNER),
        bottomStart = bottomStart.value.coerceAtLeast(NO_CORNER),
    )

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        corners().toShape().createOutline(size, layoutDirection, density)
}

/** A label wraps by word onto up to this many lines before it is cut, so a long translation keeps its meaning. */
private const val LABEL_MAX_LINES = 3

/** A spring can overshoot below zero; a corner never can. */
private val NO_CORNER = Dp.Hairline
