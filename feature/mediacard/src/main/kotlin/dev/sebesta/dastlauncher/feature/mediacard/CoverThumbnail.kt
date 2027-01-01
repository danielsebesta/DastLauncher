package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.greyInMonochrome

@Composable
internal fun CoverThumbnail(
    cover: ShownCover,
    direction: TrackChangeDirection,
    modifier: Modifier = Modifier,
) {
    val spec = if (DastTheme.reducedMotion) snap() else MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    AnimatedContent(
        targetState = cover,
        contentKey = { it.generation },
        transitionSpec = { EnterTransition.None togetherWith ExitTransition.KeepUntilTransitionsFinished },
        label = "mediaTrackCover",
        modifier = modifier
            .size(Sizes.MediaCoverSize)
            .clip(MaterialTheme.shapes.medium)
            .clearAndSetSemantics { },
    ) { shown ->
        val entered = transition.animateFloat(transitionSpec = { spec }, label = "coverEntered") { state ->
            if (state == EnterExitState.PreEnter) 0f else 1f
        }
        val left = transition.animateFloat(transitionSpec = { spec }, label = "coverLeft") { state ->
            if (state == EnterExitState.PostExit) 1f else 0f
        }
        CoverArt(art = shown.art, modifier = Modifier.fillMaxSize().coverReveal(entered, left, direction))
    }
}

private fun Modifier.coverReveal(
    entered: State<Float>,
    left: State<Float>,
    direction: TrackChangeDirection,
): Modifier = graphicsLayer {
    val scale = coverScale(entered.value, left.value)
    scaleX = scale
    scaleY = scale
    translationX = size.width * trackExitOffsetFraction(direction) * left.value
    if (entered.value < 1f) {
        shape = CoverRevealShape(entered.value, direction)
        clip = true
    }
}

@Composable
private fun CoverArt(art: ImageBitmap?, modifier: Modifier = Modifier) {
    if (art != null) {
        Image(
            bitmap = art,
            contentDescription = null,
            modifier = modifier.greyInMonochrome(),
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.mediacard_ic_headphones),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Sizes.RowIcon),
            )
        }
    }
}
