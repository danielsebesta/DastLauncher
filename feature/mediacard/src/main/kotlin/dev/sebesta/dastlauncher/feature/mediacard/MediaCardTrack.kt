package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun TrackIdentity(
    snapshot: TrackSnapshot,
    direction: TrackChangeDirection,
    announcedLabel: String,
    openLabel: String,
    playPauseLabel: String,
    onPlayPause: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val titleStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
    val artistStyle = MaterialTheme.typography.bodyMedium
    val titleColor = LocalContentColor.current
    val artistColor = MaterialTheme.colorScheme.onSurfaceVariant
    val transition = rememberTrackTransition(direction, TEXT_ENTER_SCALE, TEXT_EXIT_SCALE)
    AnimatedContent(
        targetState = snapshot,
        contentKey = { it.key },
        transitionSpec = { transition },
        label = "mediaTrackText",
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClickLabel = playPauseLabel,
                onLongClickLabel = openLabel,
                role = Role.Button,
                onClick = onPlayPause,
                onLongClick = onOpen,
            )
            .semantics {
                role = Role.Button
                contentDescription = announcedLabel
                liveRegion = LiveRegionMode.Polite
            },
    ) { track ->
        Column(
            modifier = Modifier.fillMaxWidth().clearAndSetSemantics { },
            verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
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

@Composable
internal fun SessionSwitcherChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.media_card_switch_session, label)
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(Sizes.MinTouchTarget)
            .semantics { contentDescription = description },
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
    }
}

@Composable
internal fun CoverThumbnail(
    snapshot: TrackSnapshot,
    direction: TrackChangeDirection,
    onPlayPause: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val transition = rememberTrackTransition(direction, COVER_ENTER_SCALE, COVER_EXIT_SCALE)
    AnimatedContent(
        targetState = snapshot,
        contentKey = { it.key to (it.art != null) },
        transitionSpec = { transition },
        label = "mediaTrackCover",
        modifier = modifier
            .size(Sizes.MediaCoverSize)
            .clip(MaterialTheme.shapes.medium)
            .clearAndSetSemantics { }
            .combinedClickable(onClick = onPlayPause, onLongClick = onOpen),
    ) { track ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            val art = track.art
            if (art != null) {
                Image(
                    bitmap = art,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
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
    }
}

@Composable
private fun rememberTrackTransition(
    direction: TrackChangeDirection,
    enterScale: Float,
    exitScale: Float,
): ContentTransform {
    if (DastTheme.reducedMotion) {
        return EnterTransition.None togetherWith ExitTransition.None
    }
    return trackTransition(
        direction = direction,
        enterScale = enterScale,
        exitScale = exitScale,
        spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        spatialFloatSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
    )
}

private fun trackTransition(
    direction: TrackChangeDirection,
    enterScale: Float,
    exitScale: Float,
    spatialSpec: FiniteAnimationSpec<IntOffset>,
    spatialFloatSpec: FiniteAnimationSpec<Float>,
    effectsSpec: FiniteAnimationSpec<Float>,
): ContentTransform {
    val enter = slideInHorizontally(animationSpec = spatialSpec) { width ->
        (width * trackEnterOffsetFraction(direction)).toInt()
    } + fadeIn(animationSpec = effectsSpec) +
        scaleIn(animationSpec = spatialFloatSpec, initialScale = enterScale)
    val exit = slideOutHorizontally(animationSpec = spatialSpec) { width ->
        (width * trackExitOffsetFraction(direction)).toInt()
    } + fadeOut(animationSpec = effectsSpec) +
        scaleOut(animationSpec = spatialFloatSpec, targetScale = exitScale)
    return enter togetherWith exit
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
