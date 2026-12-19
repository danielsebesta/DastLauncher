package dev.sebesta.dastlauncher.data.settings

enum class DastButtonSlot {
    Tap,
    SwipeUp,
}

operator fun DastButtonSettings.get(slot: DastButtonSlot): DastButtonAction = when (slot) {
    DastButtonSlot.Tap -> tap
    DastButtonSlot.SwipeUp -> swipeUp
}

fun DastButtonSettings.with(slot: DastButtonSlot, action: DastButtonAction): DastButtonSettings = when (slot) {
    DastButtonSlot.Tap -> copy(tap = action)
    DastButtonSlot.SwipeUp -> copy(swipeUp = action)
}
