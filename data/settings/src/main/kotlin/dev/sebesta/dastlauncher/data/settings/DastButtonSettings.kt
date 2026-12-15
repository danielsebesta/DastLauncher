package dev.sebesta.dastlauncher.data.settings

/**
 * The Dast Button: the one button in home's bottom corner on the thumb side (parity L7, X5).
 *
 * @param enabled the button is drawn at all. On by default, as the search button always was.
 * @param tap what a tap runs. Search by default; an install that had the corner quick actions on reads Quick actions.
 * @param swipeUp what a swipe up from the button runs. Camera by default; [DastButtonAction.Nothing] turns it off.
 * @param useLogo the button draws the Dast mark instead of the action's own icon. Off by default, so the icon
 *   keeps following the tap action.
 */
data class DastButtonSettings(
    val enabled: Boolean = true,
    val tap: DastButtonAction = DastButtonAction.Search,
    val swipeUp: DastButtonAction = DastButtonAction.Camera,
    val useLogo: Boolean = false,
)
