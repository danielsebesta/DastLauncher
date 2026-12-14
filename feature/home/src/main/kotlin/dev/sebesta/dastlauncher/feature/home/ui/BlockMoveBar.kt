package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.data.icons.R as IconsR

/**
 * The divider with the reset button and the drag handle. The handle sits at the thumb's end of the bar, and the bar
 * stays clear of the rail strip.
 */
@Composable
internal fun BlockMoveBar(
    thumbSide: ThumbSide,
    stripWidthDp: Int,
    actions: BlockMoveActions,
    modifier: Modifier = Modifier,
) {
    val right = thumbSide == ThumbSide.Right
    val strip = stripWidthDp.dp
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = if (right) Spacing.Large else strip.coerceAtLeast(Spacing.Large),
                end = if (right) strip.coerceAtLeast(Spacing.Large) else Spacing.Large,
            ),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val divider: @Composable () -> Unit = {
            HorizontalDivider(Modifier.weight(1f), color = DastTheme.onWallpaperColors.onWallpaperVariant)
        }
        if (right) {
            divider()
            ResetButton(actions.onReset)
            DragHandle(actions)
        } else {
            DragHandle(actions)
            ResetButton(actions.onReset)
            divider()
        }
    }
}

@Composable
private fun ResetButton(onReset: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.home_block_reset)
    FilledTonalIconButton(
        onClick = onReset,
        modifier = modifier.size(Sizes.MinTouchTarget).semantics { contentDescription = label },
    ) {
        ResetSymbol()
    }
}

/** The bundled `restart_alt` symbol, drawn from the symbol font. */
@Composable
private fun ResetSymbol(modifier: Modifier = Modifier) {
    val codepoint = MaterialSymbolCatalog.codepointOf("restart_alt") ?: return
    val fontFamily = remember { FontFamily(Font(IconsR.font.material_symbols_rounded_subset)) }
    // Sized in dp: an icon does not grow with the font scale.
    val size = with(LocalDensity.current) { Sizes.RowIcon.toSp() }
    Text(
        text = String(Character.toChars(codepoint)),
        modifier = modifier.clearAndSetSemantics {},
        color = LocalContentColor.current,
        fontFamily = fontFamily,
        fontSize = size,
    )
}

/**
 * Dragged up or down. Without a drag, the arrow keys and the "Move up", "Move down" and "Done" accessibility actions
 * do the same.
 */
@Composable
private fun DragHandle(actions: BlockMoveActions, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.home_block_handle)
    val up = stringResource(R.string.home_app_action_move_up)
    val down = stringResource(R.string.home_app_action_move_down)
    val done = stringResource(R.string.home_block_done)
    val interactions = remember { MutableInteractionSource() }
    val dragState = rememberDraggableState { actions.onDrag(it) }
    Surface(
        modifier = modifier
            .size(Sizes.MinTouchTarget)
            .draggable(
                state = dragState,
                orientation = Orientation.Vertical,
                interactionSource = interactions,
                onDragStopped = { actions.onDragEnd() },
            )
            .onKeyEvent { event ->
                val direction = when (event.key) {
                    Key.DirectionUp -> -1
                    Key.DirectionDown -> 1
                    else -> return@onKeyEvent false
                }
                if (event.type == KeyEventType.KeyDown) actions.onStep(direction)
                true
            }
            .focusable(interactionSource = interactions)
            .semantics {
                contentDescription = label
                customActions = listOf(
                    CustomAccessibilityAction(up) {
                        actions.onStep(-1)
                        true
                    },
                    CustomAccessibilityAction(down) {
                        actions.onStep(1)
                        true
                    },
                    CustomAccessibilityAction(done) {
                        actions.onDone()
                        true
                    },
                )
            },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Box(Modifier.indication(interactions, ripple()), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.SwapVert, contentDescription = null, modifier = Modifier.size(Sizes.RowIcon))
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun BlockMoveBarPreview() {
    DastLauncherTheme { BlockMoveBar(ThumbSide.Right, stripWidthDp = 48, actions = previewActions()) }
}

@Preview(widthDp = 360)
@Composable
private fun BlockMoveBarLeftThumbPreview() {
    DastLauncherTheme { BlockMoveBar(ThumbSide.Left, stripWidthDp = 48, actions = previewActions()) }
}

private fun previewActions() = BlockMoveActions({}, {}, {}, {}, {})
