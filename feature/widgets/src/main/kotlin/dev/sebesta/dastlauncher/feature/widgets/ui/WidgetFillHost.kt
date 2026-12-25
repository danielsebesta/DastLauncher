package dev.sebesta.dastlauncher.feature.widgets.ui

import android.view.ViewGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.widgets.WidgetRecovery
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession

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

@Composable
internal fun FillScreenWidget(
    placement: WidgetPlacement,
    session: WidgetHostSession,
    windowHeightDp: Int,
    onOptions: () -> Unit,
    optionActions: HostedWidgetOptionActions,
    actions: HomeInlineSlotActions,
) {
    val label = widgetLabel(placement)
    val optionsLabel = stringResource(R.string.widgets_options)
    val hosted = rememberHostedWidget(placement, session)
    val view = hosted.view
    DisposableEffect(view) {
        onDispose { (view?.parent as? ViewGroup)?.removeView(view) }
    }
    if (view != null && hosted.recovery == WidgetRecovery.Show) {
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
        WidgetRecoveryCard(
            recovery = hosted.recovery,
            label = label,
            onAction = actions.recoveryHandler(placement.uuid, hosted.onReload),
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
