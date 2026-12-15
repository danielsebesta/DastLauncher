package dev.sebesta.dastlauncher.feature.widgets.picker

import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection

/** The widgets the user can add, grouped by app. */
internal interface WidgetCatalog {
    /** Providers whose app or widget label contains [query], for the home surface that is [safeWindowHeightDp] tall. */
    fun groups(safeWindowHeightDp: Int, query: String): List<WidgetProviderGroup>

    /**
     * The providers one popup can host: an app popup only its own app's providers (widgets spec rule 9), a folder
     * popup every provider. Same grouping and query rules as [groups].
     */
    fun popupGroups(
        owner: PopupWidgetOwner,
        safeWindowHeightDp: Int,
        query: String,
    ): List<WidgetProviderGroup>

    /**
     * The [PopupWidgetOwner.key]s of every app that publishes at least one widget, for the sheets' "Add widget"
     * rows. Blocking; call it off the main thread.
     */
    fun publishingOwnerKeys(): Set<String>

    /** Blocking; call it off the main thread. */
    fun preview(selection: ProviderSelection): WidgetPreview
}
