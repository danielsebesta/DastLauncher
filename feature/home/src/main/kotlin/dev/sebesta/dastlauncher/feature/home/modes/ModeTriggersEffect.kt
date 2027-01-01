@file:Suppress("MatchingDeclarationName")

package dev.sebesta.dastlauncher.feature.home.modes

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.ui.nfc.TagReader
import javax.inject.Inject

@HiltViewModel
class ModeLifecycleViewModel @Inject constructor(
    val controller: ModeLifecycleController,
) : ViewModel()

@Composable
fun ModeTriggersEffect(
    viewModel: ModeLifecycleViewModel = hiltViewModel(),
    onTagDiscover: (String) -> Unit = {},
    onScheduleReevaluate: () -> Unit = {},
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
}
