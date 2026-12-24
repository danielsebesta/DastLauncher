package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastMark
import dev.sebesta.dastlauncher.core.designsystem.motion.AnimatedStateContent
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeIn
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeOut
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState

@Composable
internal fun DastButtonGlyph(state: DastButtonState, modifier: Modifier = Modifier) {
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    AnimatedStateContent(
        state = state,
        key = { if (it.showLogo) DastLogo else it.tap },
        transitionSpec = {
            spatialFadeIn(effects, spatial, GLYPH_HIDDEN_SCALE) togetherWith
                spatialFadeOut(effects, spatial, GLYPH_HIDDEN_SCALE) using null
        },
        modifier = modifier,
        label = "dast button glyph",
    ) { _, shown -> ButtonGlyph(shown) }
}

private data object DastLogo

@Composable
private fun ButtonGlyph(state: DastButtonState, modifier: Modifier = Modifier) {
    val app = state.tapApp
    if (state.showLogo) {
        DastMark(modifier = modifier, tint = dastButtonContent())
    } else if (app != null) {
        AppIcon(id = app.id, label = app.label, modifier = modifier, size = Sizes.RowIcon)
    } else {
        Icon(
            imageVector = state.tap.icon(state.torchOn),
            contentDescription = null,
            tint = dastButtonContent(),
            modifier = modifier.size(Sizes.RowIcon),
        )
    }
}

@Composable
private fun dastButtonContent(): Color = DastTheme.onWallpaperColors.accents.onContainer.takeOrElse {
    MaterialTheme.colorScheme.onPrimaryContainer
}

@Preview
@Composable
private fun DastButtonGlyphPreview() {
    DastLauncherTheme {
        DastButtonGlyph(DastButtonState.SearchInList)
    }
}

private const val GLYPH_HIDDEN_SCALE = 0.4f
