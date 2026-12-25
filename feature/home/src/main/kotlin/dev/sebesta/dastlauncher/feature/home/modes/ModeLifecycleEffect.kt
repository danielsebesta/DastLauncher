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
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeAnnouncement
import dev.sebesta.dastlauncher.core.ui.nfc.TagReader
import dev.sebesta.dastlauncher.feature.home.R
import javax.inject.Inject

@HiltViewModel
class ModeLifecycleViewModel @Inject constructor(
    val controller: ModeLifecycleController,
) : ViewModel()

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
            TagReader(host) { tagId ->
                controller.onTagDiscovered(tagId)
                currentOnTagDiscover(tagId)
            }
        }
    }

    LaunchedEffect(controller) {
        controller.boundaryFired.collect { currentOnScheduleReevaluate() }
    }

    val waitsForTags by controller.waitsForTags.collectAsStateWithLifecycle()
    LifecycleResumeEffect(reader, waitsForTags) {
        if (waitsForTags) reader?.start()
        onPauseOrDispose { reader?.stop() }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { controller.onForegrounded() }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { controller.onBackgrounded() }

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
            ModeActivation.DoNotDisturb -> R.string.mode_lifecycle_on_dnd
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
