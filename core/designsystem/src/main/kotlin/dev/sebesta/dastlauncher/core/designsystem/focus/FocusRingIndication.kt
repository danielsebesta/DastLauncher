package dev.sebesta.dastlauncher.core.designsystem.focus

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.LocalInputModeManager
import kotlinx.coroutines.launch

/**
 * Gives every control that reads the theme's indication (buttons, list items, chips, cards, anything `clickable`)
 * the focus ring of [FocusRing] on top of the ripple it already has, so one definition covers all of them.
 */
@Composable
internal fun ProvideFocusRingIndication(content: @Composable () -> Unit) {
    val colors = rememberFocusRingColors()
    val base = ripple()
    val indication = remember(base, colors) { FocusRingIndication(base, colors) }
    CompositionLocalProvider(LocalIndication provides indication, content = content)
}

internal class FocusRingIndication(
    private val base: IndicationNodeFactory,
    private val colors: FocusRingColors,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        FocusRingNode(interactionSource, base.create(interactionSource), colors)

    override fun equals(other: Any?): Boolean =
        other is FocusRingIndication && base == other.base && colors == other.colors

    override fun hashCode(): Int = 31 * base.hashCode() + colors.hashCode()
}

private class FocusRingNode(
    private val interactionSource: InteractionSource,
    base: DelegatableNode,
    private val colors: FocusRingColors,
) : DelegatingNode(),
    DrawModifierNode,
    CompositionLocalConsumerModifierNode {
    private var focused = false

    init {
        delegate(base)
    }

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is FocusInteraction.Focus -> focused = true
                    is FocusInteraction.Unfocus -> focused = false
                }
                invalidateDraw()
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (focused && currentValueOf(LocalInputModeManager).inputMode == InputMode.Keyboard) {
            drawFocusRingInside(colors)
        }
    }
}
