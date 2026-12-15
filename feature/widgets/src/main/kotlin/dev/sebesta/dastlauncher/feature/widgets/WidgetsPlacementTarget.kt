package dev.sebesta.dastlauncher.feature.widgets

/** Placed-widget mutations invoked by [dispatchWidgetsEvent]. */
@Suppress("TooManyFunctions")
internal interface WidgetsPlacementTarget {
    fun openOptions(uuid: String?)
    fun closeOptions()
    fun startResize()
    fun resizeHeight(heightDp: Int)
    fun finishResize()
    fun openWidgetConfigure(isSettings: Boolean)

    /** Persists whether [uuid] stands in for the glance clock; home redraws its header from the flag. */
    fun setReplacesClock(uuid: String?, replacesClock: Boolean)
    fun setFillsScreen(uuid: String?, fillsScreen: Boolean)
    fun setFullWidth(fullWidth: Boolean)
    fun moveWidget(uuid: String?, delta: Int)
    fun addToStack(uuid: String?)
    fun removeFromStack(uuid: String?)
    fun selectStackPage(stackId: String, page: Int)
    fun removeWidget(uuid: String?)
}
