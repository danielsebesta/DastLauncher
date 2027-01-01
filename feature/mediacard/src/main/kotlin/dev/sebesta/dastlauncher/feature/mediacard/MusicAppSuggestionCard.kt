package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import dev.sebesta.dastlauncher.core.designsystem.motion.RetainedAnimatedVisibility
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.toShape
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperCardSurface
import dev.sebesta.dastlauncher.data.media.HeadphoneKind
import dev.sebesta.dastlauncher.data.media.MusicAppSuggestion

@Composable
fun MusicAppSuggestionCard(
    suggestion: MusicAppSuggestion?,
    onEvent: (MusicAppSuggestionEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    RetainedAnimatedVisibility(
        value = suggestion,
        enter = fadeIn(effects) + expandVertically(spatial),
        exit = fadeOut(effects) + shrinkVertically(spatial),
        modifier = modifier,
        label = "music suggestion",
    ) { shown ->
        SuggestionBody(suggestion = shown, onEvent = onEvent)
    }
}

@Composable
private fun SuggestionBody(
    suggestion: MusicAppSuggestion,
    onEvent: (MusicAppSuggestionEvent) -> Unit,
) {
    WallpaperCardSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.Small),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            SuggestionHeader(suggestion = suggestion, onEvent = onEvent)
            OpenMusicAppButton(suggestion = suggestion, onEvent = onEvent)
        }
    }
}

@Composable
private fun SuggestionHeader(
    suggestion: MusicAppSuggestion,
    onEvent: (MusicAppSuggestionEvent) -> Unit,
) {
    val dismissLabel = stringResource(R.string.music_suggestion_dismiss_icon)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeadphonesMark()
        SuggestionText(suggestion, Modifier.weight(1f))
        IconButton(
            onClick = { onEvent(MusicAppSuggestionEvent.Dismiss) },
            modifier = Modifier
                .align(Alignment.Top)
                .size(Sizes.MinTouchTarget)
                .semantics { contentDescription = dismissLabel },
        ) {
            Icon(
                painter = painterResource(R.drawable.mediacard_ic_close),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HeadphonesMark() {
    Box(
        modifier = Modifier
            .size(Sizes.MediaCoverSize)
            .background(MaterialTheme.colorScheme.primaryContainer, AppIconShape.Cookie7.toShape()),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.mediacard_ic_headphones),
            contentDescription = null,
            modifier = Modifier.size(Sizes.RowIcon),
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun SuggestionText(suggestion: MusicAppSuggestion, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(
            when (suggestion.connection.kind) {
                HeadphoneKind.Wired -> R.string.music_suggestion_title_wired
                HeadphoneKind.Bluetooth -> R.string.music_suggestion_title_bluetooth
            },
        ),
        style = MaterialTheme.typography.titleMedium,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
private fun OpenMusicAppButton(suggestion: MusicAppSuggestion, onEvent: (MusicAppSuggestionEvent) -> Unit) {
    Button(
        onClick = { onEvent(MusicAppSuggestionEvent.Open(suggestion.packageName)) },
        modifier = Modifier.fillMaxWidth().heightIn(min = Sizes.MinTouchTarget),
        contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
    ) {
        Icon(
            painter = painterResource(R.drawable.mediacard_ic_play),
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.IconSize),
        )
        Text(
            text = stringResource(R.string.music_suggestion_open, suggestion.appLabel),
            modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
        )
    }
}
