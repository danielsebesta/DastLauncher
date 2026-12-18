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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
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

/**
 * The title and the artist, changing as one piece: on a track change both slide a little in the direction
 * of the skip, crossfade and settle on the expressive springs, never jumping. A tap toggles play/pause, a
 * long press opens the player.
 *
 * The node is a polite live region named by [announcedLabel], which the caller only moves once a track has
 * stayed put, so TalkBack hears the track the user lands on and not every one skipped past. The drawn
 * lines stay out of semantics, so a leaving track is never read as a second one.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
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
    val titleStyle = DastTheme.onWallpaperColors.shadowed(
        MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    )
    val artistStyle = DastTheme.onWallpaperColors.shadowed(MaterialTheme.typography.bodyMedium)
    val titleColor = LocalContentColor.current
    val artistColor = DastTheme.onWallpaperColors.onWallpaperVariant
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
        // The container above carries the name and the live region; the drawn lines themselves stay out
        // of semantics, so a leaving track is never read as a second one beside the arriving track.
        Column(
            modifier = Modifier.fillMaxWidth().clearAndSetSemantics { },
            verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
        ) {
            TrackTextLine(text = track.title, style = titleStyle, color = titleColor)
            TrackTextLine(text = track.artist, style = artistStyle, color = artistColor)
        }
    }
}

/**
 * One track as the transition sees it: the identity the card animates between, and the artwork that belongs
 * to it. [art] is null both when the session has none and while it has not arrived yet; the cover slot shows
 * its glyph then, so the card never flashes an empty hole or changes width between tracks.
 */
internal data class TrackSnapshot(
    val key: String,
    val title: String,
    val artist: String,
    val art: ImageBitmap?,
)

/**
 * The `"1/2"` player switcher: steps the card to the next player. It sits in the header, so a long title keeps the
 * card's width.
 */
@Composable
internal fun SessionSwitcherChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.media_card_switch_session, label)
    SuggestionChip(
        onClick = onClick,
        label = { Text(label, maxLines = 1) },
        modifier = modifier.semantics { contentDescription = description },
    )
}

/**
 * The cover as a rounded thumbnail at the card's right edge, or the headphone glyph on a quiet plate when
 * the track has no artwork. Both travel through the same spring as the text, in the same direction and at
 * the same time, so a missing cover morphs into the glyph instead of blinking out. A tap toggles
 * play/pause, a long press opens the player.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun CoverThumbnail(
    snapshot: TrackSnapshot,
    direction: TrackChangeDirection,
    openLabel: String,
    playPauseLabel: String,
    onPlayPause: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val transition = rememberTrackTransition(direction, COVER_ENTER_SCALE, COVER_EXIT_SCALE)
    AnimatedContent(
        targetState = snapshot,
        // The same track gaining or losing its artwork animates too; a refreshed bitmap for it does not.
        contentKey = { it.key to (it.art != null) },
        transitionSpec = { transition },
        label = "mediaTrackCover",
        modifier = modifier
            .size(Sizes.MediaCoverSize)
            .clip(MaterialTheme.shapes.large)
            .combinedClickable(
                onClickLabel = playPauseLabel,
                onLongClickLabel = openLabel,
                role = Role.Button,
                onClick = onPlayPause,
                onLongClick = onOpen,
            )
            .semantics {
                role = Role.Button
                contentDescription = playPauseLabel
            },
    ) { track ->
        // Visual only: the slot above is the one button, so the leaving cover adds no second target.
        Box(
            modifier = Modifier.fillMaxSize().clearAndSetSemantics { },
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
                        .background(MaterialTheme.colorScheme.surfaceVariant),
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

/**
 * The one track-change transition, shared by the text and the cover so they move together: a gentle slide
 * in the skip's direction on the spatial spring, a crossfade on the effects spring, and a small scale.
 * Nothing here is linear and nothing queues: [AnimatedContent] retargets mid-flight, so fast skipping
 * bends the running spring to the last track instead of stacking transitions. Under reduced motion the
 * scheme's specs already snap, and the transitions are dropped outright so the swap is instant and still.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
    // No size transform: the text reserves its lines and the cover its slot, so neither changes size.
    return enter togetherWith exit
}

/**
 * Title and artist keep one line count whatever the track, so a long title ellipsises instead of growing the card and
 * moving the favourites under it when the track changes. From the large font scale on there are two lines, reserved
 * even for a short name, so the height still holds steady.
 */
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
        minLines = lines,
        maxLines = lines,
        overflow = TextOverflow.Ellipsis,
    )
}
