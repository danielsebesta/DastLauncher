package dev.sebesta.dastlauncher.feature.mediacard

import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.greyInMonochrome

private const val CONTAINER_SHARE_AT_COVER = 0.15f
private const val FADE_START = 0.1f
private const val FADE_END = 0.85f

@Composable
internal fun MediaCoverGlow(art: ImageBitmap?, modifier: Modifier = Modifier) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val spec = if (DastTheme.reducedMotion) snap() else MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val container = MaterialTheme.colorScheme.secondaryContainer
    Crossfade(
        targetState = art,
        animationSpec = spec,
        label = "mediaCoverGlow",
        modifier = modifier.clearAndSetSemantics { }.fadeInto(container),
    ) { cover ->
        if (cover == null) {
            Box(Modifier.fillMaxSize())
        } else {
            Image(
                bitmap = remember(cover, container) { CoverTone.of(cover, container) },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .greyInMonochrome()
                    .blur(Sizes.MediaCoverGlowBlur, BlurredEdgeTreatment.Rectangle),
            )
        }
    }
}

private fun Modifier.fadeInto(container: Color): Modifier = drawWithCache {
    val leftToRight = layoutDirection == LayoutDirection.Ltr
    val fade = Brush.horizontalGradient(
        FADE_START to container.copy(alpha = CONTAINER_SHARE_AT_COVER),
        FADE_END to container,
        startX = if (leftToRight) 0f else size.width,
        endX = if (leftToRight) size.width else 0f,
    )
    onDrawWithContent {
        drawContent()
        drawRect(fade)
    }
}
