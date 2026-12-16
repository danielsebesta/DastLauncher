package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

// How much of the container colour lies over the cover: enough that every control keeps its contrast on any cover,
// little enough that the cover still reads as the card's picture.
private const val ARTWORK_WASH_ALPHA = 0.72f

/** The title and the artist, one button that opens the player. */
@Composable
internal fun TrackIdentity(
    state: MediaCardState,
    openLabel: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animate = state.motion == MediaCardMotion.ChangingTrack
    Column(
        modifier = modifier
            .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onOpen)
            .semantics {
                role = Role.Button
                contentDescription = openLabel
            },
        verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
    ) {
        AnimatedTrackText(
            text = state.title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = LocalContentColor.current,
            animate = animate,
        )
        AnimatedTrackText(
            text = state.artist,
            style = MaterialTheme.typography.bodyMedium,
            color = LocalContentColor.current.copy(alpha = SECONDARY_TEXT_ALPHA),
            animate = animate,
        )
    }
}

// The artist line is quieter than the title but far above the disabled alpha, so it keeps its contrast.
private const val SECONDARY_TEXT_ALPHA = 0.8f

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

/** The cover over the whole card under a wash of [wash]; a new cover fades in over the old one. */
@Composable
internal fun ArtworkBackdrop(art: ImageBitmap, wash: Color, modifier: Modifier = Modifier) {
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    Box(modifier = modifier) {
        Crossfade(targetState = art, animationSpec = effectsSpec, label = "mediaArt") { bitmap ->
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(wash.copy(alpha = ARTWORK_WASH_ALPHA)),
        )
    }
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
private fun AnimatedTrackText(
    text: String,
    style: TextStyle,
    color: Color,
    animate: Boolean,
    modifier: Modifier = Modifier,
) {
    val lines = trackTextLines()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    if (animate) {
        AnimatedContent(
            targetState = text,
            modifier = modifier,
            transitionSpec = {
                fadeIn(effectsSpec) togetherWith fadeOut(effectsSpec)
            },
            label = "mediaText",
        ) { line ->
            Text(
                text = line,
                style = style,
                color = color,
                minLines = lines,
                maxLines = lines,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else {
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
}
