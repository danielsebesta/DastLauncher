package dev.sebesta.dastlauncher.feature.widgets.ui

import android.view.ViewGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession

/**
 * The window that covers home while a widget fills the screen. Insets are left to [WidgetFillScreen], so the widget
 * itself reaches the screen edges and the close button stays clear of the status bar.
 */
@Composable
internal fun WidgetFillHost(
    label: String,
    onExit: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onExit,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnClickOutside = false,
        ),
    ) {
        WidgetFillScreen(label = label, onExit = onExit, content = content)
    }
}

/**
 * The hosted widget inside [WidgetFillHost]. The inline slot stays empty for this id so the host does not attach
 * a second view.
 */
@Composable
internal fun FillScreenWidget(
    placement: WidgetPlacement,
    session: WidgetHostSession,
    windowHeightDp: Int,
    onOptions: () -> Unit,
    optionActions: HostedWidgetOptionActions,
    onRemove: () -> Unit,
    onReplace: () -> Unit,
) {
    val label = if (placement.profileKind == WidgetProfileKind.Work) {
        stringResource(R.string.widgets_label_work, placement.savedLabel)
    } else {
        placement.savedLabel
    }
    val optionsLabel = stringResource(R.string.widgets_options)
    val appWidgetId = placement.appWidgetId
    val info = remember(appWidgetId) { session.infoFor(placement) }
    var reloads by remember { mutableIntStateOf(0) }
    val view = remember(appWidgetId, reloads, info) {
        if (appWidgetId != null && info != null) {
            runCatching { session.createView(appWidgetId, info) }.getOrNull()
        } else {
            null
        }
    }
    DisposableEffect(view) {
        onDispose { (view?.parent as? ViewGroup)?.removeView(view) }
    }
    if (view != null) {
        HostedWidgetView(
            view = view,
            label = label,
            minHeightDp = windowHeightDp.coerceAtLeast(1),
            maxHeightDp = windowHeightDp.coerceAtLeast(1),
            optionsActionLabel = optionsLabel,
            onOptions = onOptions,
            onTouchDown = {},
            onBoundsChange = {},
            modifier = Modifier.fillMaxSize(),
            optionActions = optionActions,
        )
    } else {
        val failedToBuild = appWidgetId != null && info != null
        WidgetStatusCard(
            message = stringResource(
                if (failedToBuild) R.string.widgets_could_not_load else R.string.widgets_unavailable,
            ),
            actionLabel = stringResource(
                if (failedToBuild) R.string.widgets_reload else R.string.widgets_unavailable_replace,
            ),
            onAction = { if (failedToBuild) reloads++ else onReplace() },
            onRemove = onRemove,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun WidgetFillHostPreview() {
    DastLauncherTheme {
        WidgetFillHost(label = "Weather", onExit = {}) {
            Box(Modifier.fillMaxSize())
        }
    }
}
