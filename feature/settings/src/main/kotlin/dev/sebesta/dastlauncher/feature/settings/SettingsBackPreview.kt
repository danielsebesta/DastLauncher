package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import dev.sebesta.dastlauncher.core.ui.back.BackPreview

/**
 * Calm predictive-back preview for a settings sub-page: a small shrink and fade toward the root. With
 * [reducedMotion] the page stays full size until the gesture commits (instant close, no mid-gesture motion).
 */
internal fun settingsBackScale(progress: Float, reducedMotion: Boolean): Float =
    if (reducedMotion) 1f else 1f - BACK_SCALE_DELTA * progress.coerceIn(0f, 1f)

internal fun settingsBackAlpha(progress: Float, reducedMotion: Boolean): Float =
    if (reducedMotion) 1f else 1f - BACK_ALPHA_DELTA * progress.coerceIn(0f, 1f)

/**
 * What a sub-page's shrink follows: the live gesture while the page is showing, and the progress it was left at once
 * it is leaving, since the preview is reset for the next page while this one still fades out.
 */
@Composable
internal fun rememberPageBackProgress(preview: BackPreview, leaving: Boolean): () -> Float =
    remember(preview, leaving) {
        if (leaving) {
            Snapshot.withoutReadObservation { preview.progress }.let { left -> { left } }
        } else {
            { preview.progress }
        }
    }

private const val BACK_SCALE_DELTA = 0.08f
private const val BACK_ALPHA_DELTA = 0.2f
