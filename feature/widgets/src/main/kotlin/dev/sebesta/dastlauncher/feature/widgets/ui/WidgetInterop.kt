package dev.sebesta.dastlauncher.feature.widgets.ui

import android.appwidget.AppWidgetHostView
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.feature.widgets.host.DastAppWidgetHostView

/**
 * The only place a platform widget view enters Compose. Home's arbiter owns the touch: it reads where the widget is
 * from [slot], and when it decides a touch is a long-press it calls back here, where the view lets go of the touch.
 *
 * @param label what TalkBack reads for the widget, such as "Weather, work".
 * @param optionsActionLabel the TalkBack action that does what a long-press does.
 */
@Composable
internal fun HostedWidgetView(
    view: AppWidgetHostView,
    label: String,
    heightDp: Int,
    optionsActionLabel: String,
    slot: WidgetSlotState,
    onOptions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnOptions by rememberUpdatedState(onOptions)
    DisposableEffect(view, slot) {
        slot.onLongPress = {
            (view as? DastAppWidgetHostView)?.claimTouch()
            currentOnOptions()
        }
        onDispose {
            slot.onLongPress = null
            slot.bounds = null
        }
    }
    AndroidView(
        factory = {
            (view.parent as? ViewGroup)?.removeView(view)
            view
        },
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .onGloballyPositioned { slot.bounds = it.boundsInWindow() }
            .semantics {
                contentDescription = label
                customActions = listOf(
                    CustomAccessibilityAction(optionsActionLabel) {
                        currentOnOptions()
                        true
                    },
                )
            },
    )
}

/** A provider's generated preview, drawn by the platform from its [RemoteViews]. */
@Composable
internal fun GeneratedWidgetPreview(views: RemoteViews, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context -> FrameLayout(context).also { it.addView(views.apply(context, it)) } },
        modifier = modifier,
    )
}
