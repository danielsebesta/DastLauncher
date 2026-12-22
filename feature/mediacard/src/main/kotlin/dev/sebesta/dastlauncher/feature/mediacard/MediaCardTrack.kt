package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

@Composable
internal fun TrackIdentity(
    snapshot: TrackSnapshot,
    direction: TrackChangeDirection,
    announcedLabel: String,
    openLabel: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val titleStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
    val artistStyle = MaterialTheme.typography.bodyMedium
    val titleColor = LocalContentColor.current
    val artistColor = MaterialTheme.colorScheme.onSurfaceVariant
    val reducedMotion = DastTheme.reducedMotion
    val effects = if (reducedMotion) snap() else MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = if (reducedMotion) snap() else MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    AnimatedContent(
        targetState = snapshot,
        contentKey = { it.key },
        transitionSpec = { EnterTransition.None togetherWith ExitTransition.KeepUntilTransitionsFinished },
        label = "mediaTrackText",
        modifier = modifier
            .fillMaxWidth()
            .clipToBounds()
            .semantics {
                role = Role.Button
                onClick(openLabel) {
                    onOpen()
                    true
                }
                contentDescription = announcedLabel
                liveRegion = LiveRegionMode.Polite
            },
    ) { track ->
        val shown = transition.animateFloat(transitionSpec = { effects }, label = "textShown") { state ->
            if (state == EnterExitState.Visible) 1f else 0f
        }
        val entered = transition.animateFloat(transitionSpec = { spatial }, label = "textEntered") { state ->
            if (state == EnterExitState.PreEnter) 0f else 1f
        }
        val left = transition.animateFloat(transitionSpec = { spatial }, label = "textLeft") { state ->
            if (state == EnterExitState.PostExit) 1f else 0f
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .trackTextMotion(shown, entered, left, direction)
                .clearAndSetSemantics { },
        ) {
            TrackTextLine(text = track.title, style = titleStyle, color = titleColor)
            TrackTextLine(text = track.artist, style = artistStyle, color = artistColor)
        }
    }
}

internal data class TrackSnapshot(
    val key: String,
    val title: String,
    val artist: String,
    val art: ImageBitmap?,
)

private fun Modifier.trackTextMotion(
    shown: State<Float>,
    entered: State<Float>,
    left: State<Float>,
    direction: TrackChangeDirection,
): Modifier = graphicsLayer {
    val scale = textScale(entered.value, left.value)
    compositingStrategy = CompositingStrategy.ModulateAlpha
    alpha = shown.value.coerceIn(0f, 1f)
    scaleX = scale
    scaleY = scale
    translationX = size.width * trackOffsetFraction(direction, entered.value, left.value)
}

@Composable
private fun trackTextLines(): Int = if (LocalDensity.current.fontScale >= LARGE_FONT_SCALE) 2 else 1

private const val LARGE_FONT_SCALE = 1.5f

@Composable
private fun TrackTextLine(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val lines = trackTextLines()
    Text(
        text = text,
        modifier = modifier,
        style = style,
        color = color,
        maxLines = lines,
        overflow = TextOverflow.Ellipsis,
    )
}
