package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.toShape
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperCardSurface
import dev.sebesta.dastlauncher.data.media.HeadphoneKind
import dev.sebesta.dastlauncher.data.media.MusicAppSuggestion
import kotlinx.coroutines.flow.StateFlow

@Composable
fun MusicAppSuggestionCard(
    suggestion: MusicAppSuggestion?,
    onEvent: (MusicAppSuggestionEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpressiveMotion {
        val enter =
            fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
                slideInVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) { it / 2 }
        val exit =
            fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
                slideOutVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) { it / 2 }
        AnimatedVisibility(
            visible = suggestion != null,
            enter = enter,
            exit = exit,
            modifier = modifier,
        ) {
            suggestion?.let { SuggestionBody(suggestion = it, onEvent = onEvent) }
        }
    }
}

@Composable
fun MusicAppSuggestionCard(
    suggestion: StateFlow<MusicAppSuggestion?>,
    onEvent: (MusicAppSuggestionEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val current by suggestion.collectAsState()
    MusicAppSuggestionCard(suggestion = current, onEvent = onEvent, modifier = modifier)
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
    Column(modifier) {
        Text(
            text = stringResource(
                when (suggestion.connection.kind) {
                    HeadphoneKind.Wired -> R.string.music_suggestion_title_wired
                    HeadphoneKind.Bluetooth -> R.string.music_suggestion_title_bluetooth
                },
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.music_suggestion_message, suggestion.appLabel),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
    }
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
