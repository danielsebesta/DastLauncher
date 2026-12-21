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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

private const val GLOW_ALPHA = 0.28f

@Composable
internal fun MediaCoverGlow(art: ImageBitmap?, modifier: Modifier = Modifier) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val spec = if (DastTheme.reducedMotion) snap() else MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    Crossfade(
        targetState = art,
        animationSpec = spec,
        label = "mediaCoverGlow",
        modifier = modifier.clearAndSetSemantics { },
    ) { cover ->
        if (cover == null) {
            Box(Modifier.fillMaxSize())
        } else {
            val source = remember(cover) { GlowSource.of(cover) }
            Image(
                bitmap = source,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(Sizes.MediaCoverGlowBlur, BlurredEdgeTreatment.Unbounded)
                    .alpha(GLOW_ALPHA),
            )
        }
    }
}
