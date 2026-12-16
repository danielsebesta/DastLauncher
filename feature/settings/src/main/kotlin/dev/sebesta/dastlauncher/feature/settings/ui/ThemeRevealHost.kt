package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.THEME_REVEAL_RISE_FRACTION
import dev.sebesta.dastlauncher.core.designsystem.component.ThemeSweep
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.ThemeRevealRequest
import dev.sebesta.dastlauncher.feature.settings.ThemeRevealStateMachine

internal const val THEME_REVEAL_SWEEP_TAG = "theme-reveal-sweep"

private val ThemeAnnouncementMarkerSize = 1.dp

/**
 * The theme-apply reveal (parity C14): while [request] is set, a diagonal light sweep crosses the page
 * and then the content fades in from the top. Reduced motion skips both — the new theme just appears —
 * but TalkBack still hears "Theme applied: <name>" through a polite live region. The sweep is a plain
 * canvas, so input is never blocked.
 */
@Composable
internal fun ThemeRevealHost(
    request: ThemeRevealRequest?,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reducedMotion = DastTheme.reducedMotion
    val machine = remember { ThemeRevealStateMachine() }
    val sweepProgress = remember { Animatable(0f) }
    val contentProgress = remember { Animatable(1f) }
    val sweepSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    val fadeSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val currentOnFinish by rememberUpdatedState(onFinish)

    LaunchedEffect(request) {
        val applied = request ?: return@LaunchedEffect
        val instant = reducedMotion || coroutineContext.motionDurationScale() <= 0f
        if (!machine.start(instant)) {
            currentOnFinish()
            return@LaunchedEffect
        }
        sweepProgress.snapTo(0f)
        contentProgress.snapTo(0f)
        sweepProgress.animateTo(1f, sweepSpec)
        machine.sweepFinished()
        contentProgress.animateTo(1f, fadeSpec)
        machine.fadeFinished()
        currentOnFinish()
    }

    Box(modifier) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = contentProgress.value
                    translationY = (1f - contentProgress.value) * -size.height * THEME_REVEAL_RISE_FRACTION
                },
        ) {
            content()
        }
        if (sweepProgress.value > 0f && sweepProgress.value < 1f) {
            ThemeSweep(
                progress = sweepProgress.value,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(THEME_REVEAL_SWEEP_TAG),
            )
        }
        ThemeAppliedAnnouncement(request)
    }
}

/**
 * The last applied preset's announcement, kept after the request clears so a skipped (reduced-motion)
 * reveal is still heard. Each apply remounts the marker, so TalkBack announces every time — even the
 * same preset twice.
 */
@Composable
private fun BoxScope.ThemeAppliedAnnouncement(request: ThemeRevealRequest?) {
    val presetName = request?.preset?.let { stringResource(it.label()) }
    val announcement = presetName?.let { stringResource(R.string.settings_themes_applied, it) }
    var announced by remember { mutableStateOf<Announcement?>(null) }
    SideEffect {
        if (announcement != null && request != null) {
            announced = Announcement(request.sequence, announcement)
        }
    }
    announced?.let { item ->
        key(item.sequence) {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .size(ThemeAnnouncementMarkerSize)
                    .semantics {
                        contentDescription = item.text
                        liveRegion = LiveRegionMode.Polite
                    },
            )
        }
    }
}

private data class Announcement(val sequence: Int, val text: String)
