package dev.sebesta.dastlauncher.feature.widgets

/** Placed-widget mutations invoked by [dispatchWidgetsEvent]. */
internal interface WidgetsPlacementTarget {
    fun openOptions(uuid: String?)
    fun closeOptions()
    fun startResize()
    fun resizeHeight(heightDp: Int)
    fun finishResize()
    fun openWidgetConfigure(isSettings: Boolean)
    fun setFullWidth(fullWidth: Boolean)
    fun moveWidget(uuid: String?, delta: Int)
    fun removeWidget(uuid: String?)
}
