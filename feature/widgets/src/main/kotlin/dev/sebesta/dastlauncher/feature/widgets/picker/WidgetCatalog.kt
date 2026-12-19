package dev.sebesta.dastlauncher.feature.widgets.picker

import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection

internal interface WidgetCatalog {
    fun groups(safeWindowHeightDp: Int, query: String): List<WidgetProviderGroup>

    fun popupGroups(
        owner: PopupWidgetOwner,
        safeWindowHeightDp: Int,
        query: String,
    ): List<WidgetProviderGroup>

    fun publishingOwnerKeys(): Set<String>

    fun preview(selection: ProviderSelection): WidgetPreview
}
