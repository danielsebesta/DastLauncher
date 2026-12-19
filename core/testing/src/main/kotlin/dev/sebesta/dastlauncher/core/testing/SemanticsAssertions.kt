package dev.sebesta.dastlauncher.core.testing

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val MinTouchTargetSize = 48.dp

fun SemanticsNodeInteraction.assertIsHeading(): SemanticsNodeInteraction =
    assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))

fun SemanticsNodeInteraction.assertHasRole(role: Role): SemanticsNodeInteraction =
    assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, role))

fun SemanticsNodeInteraction.assertHasContentDescription(expected: String): SemanticsNodeInteraction =
    assertContentDescriptionEquals(expected)

fun SemanticsNodeInteraction.assertMinTouchTargetHeight(
    minSize: Dp = MinTouchTargetSize,
): SemanticsNodeInteraction {
    val bounds = getUnclippedBoundsInRoot()
    val height = bounds.bottom - bounds.top
    if (height < minSize) {
        throw AssertionError(
            "Expected a node at least $minSize high, but its unclipped height was $height " +
                "(bounds $bounds) for node ${fetchSemanticsNode()}",
        )
    }
    return this
}

fun SemanticsNodeInteraction.assertMinTouchTarget(
    minSize: Dp = MinTouchTargetSize,
): SemanticsNodeInteraction {
    val bounds = getUnclippedBoundsInRoot()
    val width = bounds.right - bounds.left
    val height = bounds.bottom - bounds.top
    if (width < minSize || height < minSize) {
        throw AssertionError(
            "Expected a node at least $minSize by $minSize, but its unclipped size was " +
                "$width by $height (bounds $bounds) for node ${fetchSemanticsNode()}",
        )
    }
    return this
}
