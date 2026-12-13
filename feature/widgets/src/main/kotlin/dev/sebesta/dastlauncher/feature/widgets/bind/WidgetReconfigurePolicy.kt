package dev.sebesta.dastlauncher.feature.widgets.bind

import android.appwidget.AppWidgetProviderInfo

/**
 * Whether the options offer "Reconfigure" (widgets spec rule 14): the provider has a configure screen that can be
 * re-run for the existing widget id, which is what `WIDGET_FEATURE_RECONFIGURABLE` advertises. No configure screen
 * means no entry.
 */
internal object WidgetReconfigurePolicy {
    fun canReconfigure(info: AppWidgetProviderInfo?): Boolean = info?.configure != null
}
