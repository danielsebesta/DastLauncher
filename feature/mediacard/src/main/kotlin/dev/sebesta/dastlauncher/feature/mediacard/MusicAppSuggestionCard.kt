package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import dev.sebesta.dastlauncher.core.designsystem.shape.roundedCornerShape
import dev.sebesta.dastlauncher.core.designsystem.theme.CornerRadius
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.media.HeadphoneKind
import dev.sebesta.dastlauncher.data.media.MusicAppSuggestion
import kotlinx.coroutines.flow.StateFlow

/**
 * The headphone music-app suggestion a home slot hosts (parity row M3): shown when headphones connect and the user
 * marked a music app, dismissible once per connection. Stateless — the caller binds [MusicAppSuggestion] from
 * `data/media` and handles [MusicAppSuggestionEvent]s; the suggested app opens through the caller's launch path.
 *
 * Enter and exit use the expressive motion scheme (media controls are one of its four reserved moments); with reduced
 * motion the card appears and disappears at once. Every action is a visible 48 dp button, so nothing depends on a
 * gesture.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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

/** Collects the repository's suggestion flow, so a home slot can host the card with one call. */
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
    val onWallpaperColors = DastTheme.onWallpaperColors
    Card(
        shape = roundedCornerShape(CornerRadius.SegmentedOuter),
        colors =
        CardDefaults.cardColors(
            containerColor = onWallpaperColors.scrim,
            contentColor = onWallpaperColors.onWallpaper,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            SuggestionHeader(suggestion = suggestion, onEvent = onEvent)
            SuggestionActions(suggestion = suggestion, onEvent = onEvent)
        }
    }
}

@Composable
private fun SuggestionHeader(
    suggestion: MusicAppSuggestion,
    onEvent: (MusicAppSuggestionEvent) -> Unit,
) {
    val onWallpaperColors = DastTheme.onWallpaperColors
    val dismissLabel = stringResource(R.string.music_suggestion_dismiss_icon)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            painter = painterResource(R.drawable.mediacard_ic_headphones),
            contentDescription = stringResource(R.string.music_suggestion_headphones_icon),
            modifier = Modifier.size(Sizes.RowIcon),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text =
                stringResource(
                    when (suggestion.connection.kind) {
                        HeadphoneKind.Wired -> R.string.music_suggestion_title_wired
                        HeadphoneKind.Bluetooth -> R.string.music_suggestion_title_bluetooth
                    },
                ),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.music_suggestion_message, suggestion.appLabel),
                style = MaterialTheme.typography.bodyMedium,
                color = onWallpaperColors.onWallpaper,
            )
        }
        IconButton(
            onClick = { onEvent(MusicAppSuggestionEvent.Dismiss) },
            modifier = Modifier
                .size(Sizes.MinTouchTarget)
                .semantics { contentDescription = dismissLabel },
        ) {
            Icon(
                painter = painterResource(R.drawable.mediacard_ic_close),
                contentDescription = null,
            )
        }
    }
}

@Composable
private fun SuggestionActions(
    suggestion: MusicAppSuggestion,
    onEvent: (MusicAppSuggestionEvent) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        FilledTonalButton(
            onClick = { onEvent(MusicAppSuggestionEvent.Open(suggestion.packageName)) },
            modifier = Modifier
                .weight(1f)
                .heightIn(min = Sizes.MinTouchTarget),
        ) {
            Text(text = stringResource(R.string.music_suggestion_open, suggestion.appLabel))
        }
        // The card is the wallpaper scrim, not a surface, so the theme's primary would fall to 1.1:1 on it.
        TextButton(
            onClick = { onEvent(MusicAppSuggestionEvent.Dismiss) },
            colors = ButtonDefaults.textButtonColors(contentColor = DastTheme.onWallpaperColors.onWallpaper),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = Sizes.MinTouchTarget),
        ) {
            Text(text = stringResource(R.string.music_suggestion_not_now))
        }
    }
}
