package dev.sebesta.dastlauncher.feature.widgets.ui

import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession

@Stable
internal class HostedWidget(
    val info: AppWidgetProviderInfo?,
    val view: AppWidgetHostView?,
    val onReload: () -> Unit,
)

@Composable
internal fun rememberHostedWidget(placement: WidgetPlacement, session: WidgetHostSession): HostedWidget {
    val appWidgetId = placement.appWidgetId
    val providerChanges by session.providerChanges.collectAsState()
    val info = remember(appWidgetId, providerChanges) { session.infoFor(placement) }
    var reloads by remember { mutableIntStateOf(0) }
    val isAvailable = info != null
    val view = remember(appWidgetId, reloads, isAvailable) {
        if (appWidgetId != null && info != null) {
            runCatching { session.createView(appWidgetId, info) }.getOrNull()
        } else {
            null
        }
    }
    return remember(info, view) { HostedWidget(info, view) { reloads++ } }
}
