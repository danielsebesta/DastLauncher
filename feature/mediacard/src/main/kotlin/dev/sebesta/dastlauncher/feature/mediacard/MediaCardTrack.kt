package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.style.TextOverflow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun TrackIdentity(
    state: MediaCardState,
    openLabel: String,
    onOpen: () -> Unit,
    onStepSession: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val onWallpaper = DastTheme.onWallpaperColors
    Row(
        modifier = modifier
            .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onOpen)
            .semantics {
                role = Role.Button
                contentDescription = openLabel
            },
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (state.showAlbumArt) {
            TrackArtwork(
                art = state.albumArt,
                animate = state.motion == MediaCardMotion.ChangingTrack,
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
        ) {
            AnimatedTrackText(
                text = state.title,
                style = MaterialTheme.typography.titleMedium,
                color = onWallpaper.onWallpaper,
                animate = state.motion == MediaCardMotion.ChangingTrack,
            )
            ArtistLine(state = state, onStepSession = onStepSession)
            state.progress?.takeIf { it.durationMs > 0L }?.let { progress ->
                MediaProgressBar(progress = progress)
            }
        }
    }
}

/**
 * The artist, closed by the player switcher when there is one. From the large font scale on the switcher drops under
 * the artist: beside it, it would squeeze the name into a few letters broken mid-word.
 */
@Composable
private fun ArtistLine(state: MediaCardState, onStepSession: () -> Unit) {
    val label = state.sessionSwitcherLabel
    when {
        label == null -> ArtistText(state)

        trackTextLines() > 1 -> {
            ArtistText(state)
            SessionSwitcherChip(label = label, onClick = onStepSession)
        }

        else -> Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ArtistText(state, Modifier.weight(1f))
            SessionSwitcherChip(label = label, onClick = onStepSession)
        }
    }
}

@Composable
private fun ArtistText(state: MediaCardState, modifier: Modifier = Modifier) {
    AnimatedTrackText(
        text = state.artist,
        style = MaterialTheme.typography.bodyMedium,
        color = DastTheme.onWallpaperColors.onWallpaperVariant,
        animate = state.motion == MediaCardMotion.ChangingTrack,
        modifier = modifier,
    )
}

/**
 * The `"1/2"` player switcher. It closes the artist line rather than the title line, so a long title keeps the
 * card's width instead of wrapping into a narrow column. On the wallpaper scrim, so it takes the on-wallpaper roles
 * like the text beside it.
 */
@Composable
private fun SessionSwitcherChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.media_card_switch_session, label)
    val onWallpaper = DastTheme.onWallpaperColors
    SuggestionChip(
        onClick = onClick,
        label = { Text(label, maxLines = 1) },
        modifier = modifier.semantics { contentDescription = description },
        colors = SuggestionChipDefaults.suggestionChipColors(labelColor = onWallpaper.onWallpaper),
        border = SuggestionChipDefaults.suggestionChipBorder(
            enabled = true,
            borderColor = onWallpaper.onWallpaperVariant,
        ),
    )
}

@Composable
private fun TrackArtwork(
    art: ImageBitmap?,
    animate: Boolean,
) {
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    if (animate) {
        AnimatedContent(
            targetState = art,
            transitionSpec = {
                fadeIn(effectsSpec) togetherWith fadeOut(effectsSpec)
            },
            label = "mediaArt",
        ) { bitmap ->
            TrackArtworkContent(art = bitmap)
        }
    } else {
        TrackArtworkContent(art = art)
    }
}

@Composable
private fun TrackArtworkContent(art: ImageBitmap?) {
    val shape = MaterialTheme.shapes.small
    if (art != null) {
        Image(
            bitmap = art,
            contentDescription = null,
            modifier = Modifier
                .size(Sizes.MediaArtwork)
                .clip(shape),
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            modifier = Modifier
                .size(Sizes.MediaArtwork)
                .clip(shape),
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
