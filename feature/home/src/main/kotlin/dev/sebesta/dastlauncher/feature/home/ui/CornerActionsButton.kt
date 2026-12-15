package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.shape.roundedCornerShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.home.R

/**
 * The optional corner quick-action button (parity X5): a 48 dp target over the action button, named for
 * TalkBack and springing to tighter corners while pressed like the action button does.
 */
@Composable
internal fun CornerActionsButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val label = stringResource(R.string.home_corner_actions)
    ExpressiveMotion {
        val corner by animateDpAsState(
            targetValue = if (pressed) HomeTokens.CornerActionPressedCorner else HomeTokens.CornerActionCorner,
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "corner action corner",
        )
        Box(
            modifier = modifier
                .size(HomeTokens.CornerActionSize)
                .clip(roundedCornerShape(corner))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .clickable(
                    interactionSource = interactions,
                    indication = ripple(),
                    role = Role.Button,
                    onClickLabel = label,
                    onClick = onClick,
                )
                .testTag(HomeTestTags.CORNER_ACTION_BUTTON),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(Sizes.RowIcon),
            )
        }
    }
}

@Preview
@Composable
private fun CornerActionsButtonPreview() {
    DastLauncherTheme {
        CornerActionsButton(onClick = {})
    }
}
