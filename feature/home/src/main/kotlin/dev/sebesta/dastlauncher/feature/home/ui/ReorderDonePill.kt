package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeIn
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeOut
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.R

private const val HIDDEN_SCALE = 0.8f

@Composable
internal fun BoxScope.ReorderDonePill(visible: Boolean, onDone: () -> Unit) {
    ExpressiveMotion {
        val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
        AnimatedVisibility(
            visible = visible,
            enter = spatialFadeIn(effects, spatial, initialScale = HIDDEN_SCALE),
            exit = spatialFadeOut(effects, spatial, targetScale = HIDDEN_SCALE),
            modifier = Modifier.align(Alignment.BottomCenter).safeDrawingPadding(),
            label = "reorder done",
        ) {
            Button(
                onClick = onDone,
                shape = CircleShape,
                contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                modifier = Modifier
                    .padding(bottom = HomeTokens.ActionButtonBottomMargin)
                    .heightIn(min = HomeTokens.ActionButtonSize)
                    .testTag(HomeTestTags.REORDER_DONE),
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
                Text(
                    text = stringResource(R.string.home_edit_favourites_done),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
                )
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 160)
@Composable
private fun ReorderDonePillPreview() {
    DastLauncherTheme {
        Box {
            ReorderDonePill(visible = true, onDone = {})
        }
    }
}
