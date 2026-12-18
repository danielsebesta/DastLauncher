@file:OptIn(ExperimentalMaterial3Api::class)

package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

// TooltipBox, PlainTooltip and rememberTooltipState are still experimental in Material 3 1.5.0; this file is the
// only place that opts in.

/**
 * A plain tooltip on a control whose glyph alone does not say what it does: long-press or hover shows [text],
 * and TalkBack offers the same words through the anchor's own semantics. Only the plain form is wrapped; a
 * tooltip with a title and an action is a small dialog wearing a tooltip's clothes and should be built as one.
 *
 * The tooltip is never the control's only name: the anchor in [content] keeps its own content description, and
 * [text] adds the explanation the description has no room for ("Work profile: apps and data stay separate").
 * The bubble sits above the anchor, clear of the thumb that long-pressed it, and its width grows at large font
 * scales so a 200 % font wraps into a readable block instead of a tall sliver. Showing and hiding ride the
 * theme's motion scheme, a snap under reduced motion. The bubble follows the anchor in RTL; the text inside
 * aligns to the start edge either way.
 */
@Composable
fun DastTooltip(
    text: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val maxWidth = if (LocalDensity.current.fontScale >= LARGE_FONT_SCALE) {
        LARGE_FONT_MAX_WIDTH
    } else {
        DEFAULT_MAX_WIDTH
    }
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            positioning = TooltipAnchorPosition.Above,
            spacingBetweenTooltipAndAnchor = Spacing.Small,
        ),
        tooltip = {
            PlainTooltip(maxWidth = maxWidth) {
                Text(text = text)
            }
        },
        state = rememberTooltipState(isPersistent = false),
        modifier = modifier,
        content = content,
    )
}

private const val LARGE_FONT_SCALE = 1.3f

// Material's plain tooltip width, widened at large font scales so the text wraps into a block, not a sliver.
private val DEFAULT_MAX_WIDTH = 200.dp
private val LARGE_FONT_MAX_WIDTH = 280.dp

@Preview(widthDp = 360)
@Composable
private fun DastTooltipPreview() {
    DastLauncherTheme {
        DastTooltip(text = "Work profile: apps and data stay separate") {
            IconButton(onClick = {}) {
                Icon(
                    painter = painterResource(R.drawable.designsystem_ic_work),
                    contentDescription = "Work profile",
                )
            }
        }
    }
}

@Preview(widthDp = 360, fontScale = 2f, locale = "ar")
@Composable
private fun DastTooltipLargeFontRtlPreview() {
    DastLauncherTheme {
        DastTooltip(text = "Work profile: apps and data stay separate") {
            IconButton(onClick = {}) {
                Icon(
                    painter = painterResource(R.drawable.designsystem_ic_work),
                    contentDescription = "Work profile",
                )
            }
        }
    }
}
