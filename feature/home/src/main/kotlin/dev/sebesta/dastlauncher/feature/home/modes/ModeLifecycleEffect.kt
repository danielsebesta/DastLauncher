@file:Suppress("MatchingDeclarationName")

package dev.sebesta.dastlauncher.feature.home.modes

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeAnnouncement
import dev.sebesta.dastlauncher.feature.home.R
import javax.inject.Inject

/*
 * The one home insertion point for mode triggers: call ModeLifecycleEffect()
 * once from HomeRoute (beside the existing ON_START/ON_STOP effects) and
 * render the home overlay from ModeLifecycleController.activeMode.
 *
 * Lifecycle mapping is exact: ON_RESUME starts the NFC reader and
 * foregrounds the state machine, ON_PAUSE stops the reader first and then
 * backgrounds it, so no tag can be read while home is not in the
 * foreground (D8) - including multi-window, where the unfocused window is
 * paused, and the settings bind sheet, which pauses home and runs its own
 * reader while it is up. Disposal (activity destroyed, configuration
 * change) also stops the reader; the recreated home resumes it.
 *
 * Clock/timezone changes are observed with a dynamic, non-exported
 * receiver registered while home is composed: those are protected system
 * broadcasts, and re-evaluating then keeps the inexact alarm honest
 * without a manifest receiver. A change after home is destroyed is picked
 * up by the re-evaluation on the next resume.
 *
 * Announcements render in one polite live region and nowhere else: no
 * announceForAccessibility on top, so TalkBack never speaks twice. The
 * text stays until the next announcement replaces it; it is visually
 * present only as the switcher summary the parent splices in, so this
 * composable renders it at zero visual weight through the semantics-only
 * text below. If the parent prefers, it can collect
 * ModeLifecycleController.announcements itself and drop this rendering -
 * but exactly one of the two must exist.
 */

@HiltViewModel
class ModeLifecycleViewModel @Inject constructor(
    val controller: ModeLifecycleController,
) : ViewModel()

/**
 * @param onTagDiscover also receives every tag the reader sees, for a host whose own state (the home
 *   overlay snapshot) must resolve the same tap. The tag id stays in memory: never stored, never logged.
 * @param onScheduleReevaluate called after a boundary alarm or a clock/timezone change has been
 *   re-evaluated, so a host snapshot re-resolves instead of showing the pre-boundary mode until its next
 *   start. It is not called for pin or NFC changes, which the host already sees through its own inputs.
 * @param renderAnnouncements false when the host already speaks mode changes itself (home's live region
 *   and mode-notice snackbar); exactly one channel may render them or TalkBack speaks twice.
 */
@Composable
@Suppress("LongMethod")
fun ModeLifecycleEffect(
    modifier: Modifier = Modifier,
    viewModel: ModeLifecycleViewModel = hiltViewModel(),
    onTagDiscover: (String) -> Unit = {},
    onScheduleReevaluate: () -> Unit = {},
    renderAnnouncements: Boolean = true,
) {
    val controller = viewModel.controller
    val activity = LocalActivity.current
    val context = LocalContext.current
    val currentOnTagDiscover by rememberUpdatedState(onTagDiscover)
    val currentOnScheduleReevaluate by rememberUpdatedState(onScheduleReevaluate)

    val reader = remember(activity, controller) {
        activity?.let { host ->
            ModeNfcReader(host) { tagId ->
                controller.onTagDiscovered(tagId)
                currentOnTagDiscover(tagId)
            }
        }
    }

    // The boundary alarm can fire while home is composed (foreground or stopped behind an app): the
    // controller has already re-derived the mode, armed the next alarm and queued any wallpaper work
    // before this runs, so the host only has to re-resolve its own snapshot.
    LaunchedEffect(controller) {
        controller.boundaryFired.collect { currentOnScheduleReevaluate() }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        controller.onForegrounded()
        reader?.start()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        // Reader off first: from here on no tag may be read.
        reader?.stop()
        controller.onBackgrounded()
    }
    DisposableEffect(reader) {
        onDispose { reader?.stop() }
    }

    // Clock/timezone changes while home exists; dynamic and non-exported.
    DisposableEffect(context, controller) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context, intent: Intent) {
                controller.onClockChanged()
                currentOnScheduleReevaluate()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose { context.unregisterReceiver(receiver) }
    }

    var announcement by remember { mutableStateOf<ModeAnnouncement?>(null) }
    LaunchedEffect(controller, renderAnnouncements) {
        if (renderAnnouncements) {
            controller.announcements.collect { announcement = it }
        }
    }
    val text = if (renderAnnouncements) announcement?.let { announcementText(it) } else null
    if (text != null) {
        // Semantics-only live region: announced by TalkBack, no visual
        // presence of its own (the switcher row shows the same state).
        Box(
            modifier = modifier
                .size(1.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = text
                },
        )
    }
}

@Composable
private fun announcementText(announcement: ModeAnnouncement): String = when (announcement) {
    is ModeAnnouncement.ModeOn -> stringResource(
        when (announcement.activation) {
            ModeActivation.Manual -> R.string.mode_lifecycle_on_pinned
            ModeActivation.Nfc -> R.string.mode_lifecycle_on_nfc
            ModeActivation.Schedule -> R.string.mode_lifecycle_on_schedule
            ModeActivation.None -> R.string.mode_lifecycle_on
        },
        announcement.modeName,
    )

    ModeAnnouncement.Automatic -> stringResource(R.string.mode_lifecycle_automatic)

    is ModeAnnouncement.KeptManualPin ->
        stringResource(R.string.mode_lifecycle_kept_pinned, announcement.modeName)

    ModeAnnouncement.UnknownTag -> stringResource(R.string.mode_lifecycle_unknown_tag)
}
