package dev.sebesta.dastlauncher.data.settings

internal data class GestureBindings(
    val swipeUp: GestureAction,
    val swipeDown: GestureAction,
    val doubleTap: GestureAction,
    val longPress: GestureAction,
    val homePressedWhileHome: GestureAction = GestureAction.Nothing,
) {
    fun bindsOpenSearch(): Boolean =
        listOf(swipeUp, swipeDown, doubleTap, longPress, homePressedWhileHome).any { action ->
            action == GestureAction.OpenSearch
        }
}
