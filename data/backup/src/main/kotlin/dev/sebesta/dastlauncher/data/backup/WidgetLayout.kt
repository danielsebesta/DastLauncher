package dev.sebesta.dastlauncher.data.backup

data class WidgetLayout(
    val surface: WidgetSurface,
    val hostAppKey: String? = null,
    val stackId: String? = null,
    val stackOrder: Int = 0,
    val heightDp: Int,
    val savedLabel: String,
    val fullWidth: Boolean = false,
    /** Position within the surface; ties keep file order, so a file without it reads in the order written. */
    val sortOrder: Int = 0,
    /** When true the widget covers the screen. A file without the field reads as false. */
    val fillsScreen: Boolean = false,
    /**
     * When true the widget stands in for the glance clock; the date stays below it (parity W3). Mutually
     * exclusive with [fillsScreen]: a file setting both reads as filling the screen. A file without the field
     * reads as false.
     */
    val replacesClock: Boolean = false,
)
