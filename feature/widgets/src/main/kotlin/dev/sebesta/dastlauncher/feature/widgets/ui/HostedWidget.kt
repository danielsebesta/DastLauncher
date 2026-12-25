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
import dev.sebesta.dastlauncher.data.widgets.WidgetRecovery
import dev.sebesta.dastlauncher.data.widgets.WidgetRecoveryDecision
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession

@Stable
internal class HostedWidget(
    val info: AppWidgetProviderInfo?,
    val view: AppWidgetHostView?,
    val recovery: WidgetRecovery,
    val onReload: () -> Unit,
)

@Composable
internal fun rememberHostedWidget(placement: WidgetPlacement, session: WidgetHostSession): HostedWidget {
    val appWidgetId = placement.appWidgetId
    val providerChanges by session.providerChanges.collectAsState()
    val starts by session.startCount.collectAsState()
    val info = remember(appWidgetId, providerChanges, starts) { session.infoFor(placement) }
    var reloads by remember { mutableIntStateOf(0) }
    val isAvailable = info != null
    val view = remember(appWidgetId, reloads, isAvailable) {
        if (appWidgetId != null && info != null) {
            runCatching { session.createView(appWidgetId, info) }.getOrNull()
        } else {
            null
        }
    }
    val recovery = remember(placement, info, view, providerChanges, starts) {
        val observation = session.observe(placement, info).copy(providerCrashed = info != null && view == null)
        WidgetRecoveryDecision.of(placement.profileKind, observation).recovery
    }
    return remember(info, view, recovery) { HostedWidget(info, view, recovery) { reloads++ } }
}
