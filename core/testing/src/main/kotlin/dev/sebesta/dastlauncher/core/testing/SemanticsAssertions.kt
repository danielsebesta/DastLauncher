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

/**
 * Asserts the node carries heading semantics, so TalkBack heading navigation stops on it.
 *
 * This is the property-presence check (`Heading` set on the node), not a text check: any text a
 * heading shows is still asserted by finding the node itself.
 */
fun SemanticsNodeInteraction.assertIsHeading(): SemanticsNodeInteraction =
    assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))

/** Asserts the node's semantics role is exactly [role], for example [Role.Button] on a custom button. */
fun SemanticsNodeInteraction.assertHasRole(role: Role): SemanticsNodeInteraction =
    assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, role))

/**
 * Asserts the node's content descriptions are exactly [expected].
 *
 * This is stricter than finding a node by content description, which only needs one matching entry:
 * a merged node that accumulates descriptions from its children must keep using that finder instead.
 */
fun SemanticsNodeInteraction.assertHasContentDescription(expected: String): SemanticsNodeInteraction =
    assertContentDescriptionEquals(expected)

/**
 * Asserts the node's unclipped height is at least [minSize] (48 dp by default, the smallest touch
 * target in `docs/design/accessibility.md`).
 *
 * The comparison is exact and reads the unclipped bounds in root, in dp. The upstream
 * `assertHeightIsAtLeast` allows a 0.5 dp tolerance and would silently weaken this check.
 */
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

/**
 * Asserts the node's unclipped size is at least [minSize] by [minSize] (48 dp by default, the
 * smallest touch target in `docs/design/accessibility.md`).
 *
 * The comparison is exact and reads the unclipped bounds in root, in dp. The upstream
 * `assertWidthIsAtLeast`/`assertHeightIsAtLeast` allow a 0.5 dp tolerance and would silently
 * weaken this check.
 */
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
