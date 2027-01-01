package dev.sebesta.dastlauncher.feature.widgets

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetManagerGateway
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetProviderLookup
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostGateway
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostLifecycle
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetOrphanSweeper

internal fun widgetSession(gateway: WidgetHostGateway, manager: WidgetManagerGateway) = WidgetHostSession(
    host = gateway,
    manager = manager,
    lifecycle = WidgetHostLifecycle(gateway),
    sweeper = WidgetOrphanSweeper(gateway),
    lookup = WidgetProviderLookup(manager, FakeWidgetProfiles()),
)
