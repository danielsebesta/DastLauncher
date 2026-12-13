package dev.sebesta.dastlauncher.feature.widgets.picker

import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection

/** The widgets the user can add, grouped by app. */
internal interface WidgetCatalog {
    /** Providers whose app or widget label contains [query], for the home surface that is [safeWindowHeightDp] tall. */
    fun groups(safeWindowHeightDp: Int, query: String): List<WidgetProviderGroup>

    /** Blocking; call it off the main thread. */
    fun preview(selection: ProviderSelection): WidgetPreview
}
