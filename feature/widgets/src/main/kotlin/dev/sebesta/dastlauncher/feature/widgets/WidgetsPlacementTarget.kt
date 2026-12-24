package dev.sebesta.dastlauncher.feature.widgets

@Suppress("TooManyFunctions")
internal interface WidgetsPlacementTarget {
    fun openOptions(uuid: String?)
    fun closeOptions()
    fun startResize()
    fun resizeHeight(heightDp: Int)
    fun finishResize()
    fun openWidgetConfigure(isSettings: Boolean)

    fun setReplacesClock(uuid: String?, replacesClock: Boolean)
    fun setFillsScreen(uuid: String?, fillsScreen: Boolean)
    fun setFullWidth(fullWidth: Boolean)
    fun moveWidget(uuid: String?, delta: Int)
    fun openStackEditor(uuid: String?)
    fun closeStackEditor()
    fun addToStack(uuid: String)
    fun moveInStack(uuid: String, delta: Int)
    fun removeFromStack(uuid: String?)
    fun selectStackPage(stackId: String, page: Int)
    fun removeWidget(uuid: String?)
}
