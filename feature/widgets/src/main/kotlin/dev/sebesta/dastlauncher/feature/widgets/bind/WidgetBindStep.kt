package dev.sebesta.dastlauncher.feature.widgets.bind

import android.content.Intent
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetCommit

internal sealed interface WidgetBindStep {
    data class AskBindConsent(val uuid: String, val intent: Intent) : WidgetBindStep

    data class Configure(val uuid: String, val appWidgetId: Int) : WidgetBindStep

    data class Reconfigure(val uuid: String, val appWidgetId: Int) : WidgetBindStep

    data class Placed(val commit: WidgetCommit) : WidgetBindStep

    data class Cancelled(val reason: CancelReason) : WidgetBindStep
}

internal enum class CancelReason {
    BindDenied,
    ConfigureCancelled,

    Unknown,
}
