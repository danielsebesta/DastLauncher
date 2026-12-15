package dev.sebesta.dastlauncher.data.settings

/** Which of the Dast Button's two actions a picker changes. */
enum class DastButtonSlot {
    Tap,
    SwipeUp,
}

/** The action stored for [slot]. */
operator fun DastButtonSettings.get(slot: DastButtonSlot): DastButtonAction = when (slot) {
    DastButtonSlot.Tap -> tap
    DastButtonSlot.SwipeUp -> swipeUp
}

/** These settings with [action] in [slot]. */
fun DastButtonSettings.with(slot: DastButtonSlot, action: DastButtonAction): DastButtonSettings = when (slot) {
    DastButtonSlot.Tap -> copy(tap = action)
    DastButtonSlot.SwipeUp -> copy(swipeUp = action)
}
