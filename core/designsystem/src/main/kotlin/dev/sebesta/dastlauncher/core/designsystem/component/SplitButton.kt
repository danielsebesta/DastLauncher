package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

// SplitButtonLayout and the SplitButtonDefaults buttons are stable in Material 3 1.5.0, so this file needs no
// experimental opt-in. The wrapper exists for the house rules below, not to hide an annotation.

/**
 * A primary action with a menu of its variants beside it: "Open" with "Open in work profile" and friends behind
 * the chevron. The wide half runs [onClick] at once; the narrow half only opens the menu, so the common case
 * stays one tap.
 *
 * The menu itself is the caller's, in [menu], anchored to this button's box; [menuExpanded] is hoisted so the
 * caller closes it on selection and on dismiss. TalkBack hears the narrow half as [menuContentDescription]
 * ("More ways to open") with an expanded or collapsed state, never as a bare "on/off" toggle, and the chevron
 * is decorative. The chevron turns to point down while the menu is open, on the theme's spatial spring (a snap
 * under reduced motion); the turn reverses in RTL, where the auto-mirrored chevron starts pointing the other
 * way. At a 200 % font scale the label wraps inside a button that grows past [Sizes.MinTouchTarget] instead of
 * ellipsising, so keep [label] to a word or two.
 *
 * @param icon an optional glyph before the label; it is decorative, so pass a null content description.
 */
@Composable
fun DastSplitButton(
    label: String,
    onClick: () -> Unit,
    menuExpanded: Boolean,
    onMenuExpandedChange: (Boolean) -> Unit,
    menuContentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: @Composable RowScope.() -> Unit = {},
    menu: @Composable () -> Unit = {},
) {
    val expandedState = stringResource(R.string.designsystem_state_expanded)
    val collapsedState = stringResource(R.string.designsystem_state_collapsed)
    // The chevron glyph is auto-mirrored: in RTL it points to the start, so the quarter turn to "down" goes the
    // other way or it would end up pointing up.
    val downTurn = if (LocalLayoutDirection.current == LayoutDirection.Ltr) DOWN_TURN else -DOWN_TURN
    val chevronTurn by animateFloatAsState(
        targetValue = if (menuExpanded) downTurn else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "splitButtonChevron",
    )
    Box(modifier) {
        SplitButtonLayout(
            leadingButton = {
                SplitButtonDefaults.LeadingButton(
                    onClick = onClick,
                    modifier = Modifier.heightIn(min = Sizes.MinTouchTarget),
                    enabled = enabled,
                ) {
                    icon()
                    Spacer(Modifier.width(Spacing.Small))
                    Text(text = label, textAlign = TextAlign.Center)
                }
            },
            trailingButton = {
                SplitButtonDefaults.TrailingButton(
                    checked = menuExpanded,
                    onCheckedChange = onMenuExpandedChange,
                    modifier = Modifier
                        .heightIn(min = Sizes.MinTouchTarget)
                        .semantics {
                            contentDescription = menuContentDescription
                            stateDescription = if (menuExpanded) expandedState else collapsedState
                        },
                    enabled = enabled,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.designsystem_ic_chevron_end),
                        contentDescription = null,
                        modifier = Modifier
                            .size(Sizes.SmallIcon)
                            .graphicsLayer { rotationZ = chevronTurn },
                    )
                }
            },
        )
        menu()
    }
}

private const val DOWN_TURN = 90f

@Preview(widthDp = 360)
@Composable
private fun DastSplitButtonPreview() {
    DastLauncherTheme {
        DastSplitButton(
            label = "Open",
            onClick = {},
            menuExpanded = false,
            onMenuExpandedChange = {},
            menuContentDescription = "More ways to open",
        )
    }
}

@Preview(widthDp = 360, fontScale = 2f, locale = "ar")
@Composable
private fun DastSplitButtonLargeFontRtlPreview() {
    DastLauncherTheme {
        DastSplitButton(
            label = "Open",
            onClick = {},
            menuExpanded = true,
            onMenuExpandedChange = {},
            menuContentDescription = "More ways to open",
        )
    }
}
