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
import androidx.compose.foundation.shape.RoundedCornerShape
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
            .clickable(onClick = onOpen)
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
                contentDescription = openLabel,
                onClick = onOpen,
                animate = state.motion == MediaCardMotion.ChangingTrack,
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedTrackText(
                    text = state.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = onWallpaper.onWallpaper,
                    animate = state.motion == MediaCardMotion.ChangingTrack,
                    modifier = Modifier.weight(1f),
                )
                state.sessionSwitcherLabel?.let { label ->
                    SessionSwitcherChip(label = label, onClick = onStepSession)
                }
            }
            AnimatedTrackText(
                text = state.artist,
                style = MaterialTheme.typography.bodyMedium,
                color = onWallpaper.onWallpaperVariant,
                animate = state.motion == MediaCardMotion.ChangingTrack,
            )
            state.progress?.takeIf { it.durationMs > 0L }?.let { progress ->
                MediaProgressBar(progress = progress)
            }
        }
    }
}

@Composable
private fun SessionSwitcherChip(
    label: String,
    onClick: () -> Unit,
) {
    val description = stringResource(R.string.media_card_switch_session, label)
    SuggestionChip(
        onClick = onClick,
        label = { Text(label) },
        modifier = Modifier.semantics { contentDescription = description },
    )
}

@Composable
private fun TrackArtwork(
    art: ImageBitmap?,
    contentDescription: String,
    onClick: () -> Unit,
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
            TrackArtworkContent(
                art = bitmap,
                contentDescription = contentDescription,
                onClick = onClick,
            )
        }
    } else {
        TrackArtworkContent(art = art, contentDescription = contentDescription, onClick = onClick)
    }
}

@Composable
private fun TrackArtworkContent(
    art: ImageBitmap?,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(Spacing.Small)
    if (art != null) {
        Image(
            bitmap = art,
            contentDescription = contentDescription,
            modifier = Modifier
                .size(Sizes.AppRowMinHeight)
                .clip(shape)
                .clickable(onClick = onClick),
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            modifier = Modifier
                .size(Sizes.AppRowMinHeight)
                .clip(shape)
                .clickable(onClick = onClick),
        )
    }
}

@Composable
private fun AnimatedTrackText(
    text: String,
    style: TextStyle,
    color: Color,
    animate: Boolean,
    modifier: Modifier = Modifier,
) {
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
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else {
        Text(
            text = text,
            modifier = modifier,
            style = style,
            color = color,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
