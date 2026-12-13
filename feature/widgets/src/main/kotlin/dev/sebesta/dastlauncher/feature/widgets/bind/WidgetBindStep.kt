package dev.sebesta.dastlauncher.feature.widgets.bind

import android.content.Intent
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetCommit

/** What the screen does next after a step of adding a widget. */
internal sealed interface WidgetBindStep {
    /** The system asks the user to allow this app to bind the widget; the answer comes back as a bind result. */
    data class AskBindConsent(val uuid: String, val intent: Intent) : WidgetBindStep

    /** The provider's configure screen opens through the host; its answer comes back as a configure result. */
    data class Configure(val uuid: String, val appWidgetId: Int) : WidgetBindStep

    /** The configure screen re-opens for a widget that is already placed; its answer keeps the placement either way. */
    data class Reconfigure(val uuid: String, val appWidgetId: Int) : WidgetBindStep

    data class Placed(val commit: WidgetCommit) : WidgetBindStep

    data class Cancelled(val reason: CancelReason) : WidgetBindStep
}

internal enum class CancelReason {
    BindDenied,
    ConfigureCancelled,

    /** A result for a placement that is gone, such as one the cold-start sweep already removed. */
    Unknown,
}
