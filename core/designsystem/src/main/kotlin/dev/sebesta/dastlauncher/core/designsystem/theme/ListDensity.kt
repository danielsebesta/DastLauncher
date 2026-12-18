package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * How much room a list row takes: a discrete preset, like [FontSize], that the setting and the backup store
 * by [key]. It moves the row pitch and the icon together, because either alone does nothing — a shorter
 * minimum height under the same icon and padding leaves the row exactly as tall, and a smaller icon in the
 * same pitch only adds air.
 *
 * [Normal] is the pitch the launcher has always drawn ([Sizes.HomeRowMinHeight] with [Sizes.HomeRowIcon]),
 * so choosing nothing changes nothing. [Compact] stops at [Sizes.MinTouchTarget]: denser than that would
 * shrink the touch target below the smallest the design system allows anywhere, which a one-handed
 * launcher must not trade for one more row. [Large] is for the opposite hand: a taller pitch and the large
 * icon, for reaching and reading at arm's length. The vertical padding inside the row does not change with
 * the preset; at every step the icon plus that padding is what the pitch is made of.
 *
 * @property key the stable name the setting and the backup store. It never changes once released.
 * @property rowMinHeight the row's minimum height, and so the list's pitch while labels stay on one line.
 * @property iconSize the app icon on the row.
 */
enum class ListDensity(val key: String, val rowMinHeight: Dp, val iconSize: Dp) {
    Compact("compact", rowMinHeight = Sizes.MinTouchTarget, iconSize = Sizes.AppIconSmall),
    Normal("normal", rowMinHeight = Sizes.HomeRowMinHeight, iconSize = Sizes.HomeRowIcon),
    Large("large", rowMinHeight = 64.dp, iconSize = Sizes.AppIconLarge),
    ;

    companion object {
        /** The density stored under [key]; [Normal] when nothing is stored or the key is not one this version knows. */
        fun fromKey(key: String?): ListDensity = entries.firstOrNull { it.key == key } ?: Normal
    }
}
