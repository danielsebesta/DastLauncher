package dev.sebesta.dastlauncher.core.gestures

/**
 * The seven configurable bindings. Defaults match the gestures spec section 2.1 table.
 * Two gestures may share an action, and [GestureAction.Nothing] is allowed on every row.
 */
data class GestureBindings(
    val swipeUp: GestureAction = GestureAction.OpenSearch,
    val swipeDown: GestureAction = GestureAction.NotificationShade,
    val doubleTap: GestureAction = GestureAction.Nothing,
    val longPress: GestureAction = GestureAction.OpenHomeMenu,
    val rowSwipeTowardThumb: GestureAction = GestureAction.OpenAppSheet,
    val rowSwipeTowardOther: GestureAction = GestureAction.OpenAppSheet,
    val homeWhileHome: GestureAction = GestureAction.OpenSearch,
) {
    operator fun get(gesture: ConfigurableGesture): GestureAction = when (gesture) {
        ConfigurableGesture.SwipeUp -> swipeUp
        ConfigurableGesture.SwipeDown -> swipeDown
        ConfigurableGesture.DoubleTap -> doubleTap
        ConfigurableGesture.LongPress -> longPress
        ConfigurableGesture.RowSwipeTowardThumb -> rowSwipeTowardThumb
        ConfigurableGesture.RowSwipeTowardOther -> rowSwipeTowardOther
        ConfigurableGesture.HomeWhileHome -> homeWhileHome
    }

    fun with(gesture: ConfigurableGesture, action: GestureAction): GestureBindings = when (gesture) {
        ConfigurableGesture.SwipeUp -> copy(swipeUp = action)
        ConfigurableGesture.SwipeDown -> copy(swipeDown = action)
        ConfigurableGesture.DoubleTap -> copy(doubleTap = action)
        ConfigurableGesture.LongPress -> copy(longPress = action)
        ConfigurableGesture.RowSwipeTowardThumb -> copy(rowSwipeTowardThumb = action)
        ConfigurableGesture.RowSwipeTowardOther -> copy(rowSwipeTowardOther = action)
        ConfigurableGesture.HomeWhileHome -> copy(homeWhileHome = action)
    }

    fun actions(): List<GestureAction> = listOf(
        swipeUp,
        swipeDown,
        doubleTap,
        longPress,
        rowSwipeTowardThumb,
        rowSwipeTowardOther,
        homeWhileHome,
    )

    companion object {
        val Defaults = GestureBindings()

        val AllNothing = GestureBindings(
            swipeUp = GestureAction.Nothing,
            swipeDown = GestureAction.Nothing,
            doubleTap = GestureAction.Nothing,
            longPress = GestureAction.Nothing,
            rowSwipeTowardThumb = GestureAction.Nothing,
            rowSwipeTowardOther = GestureAction.Nothing,
            homeWhileHome = GestureAction.Nothing,
        )
    }
}
