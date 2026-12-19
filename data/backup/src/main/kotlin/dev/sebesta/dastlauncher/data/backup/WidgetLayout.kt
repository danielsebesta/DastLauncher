package dev.sebesta.dastlauncher.data.backup

data class WidgetLayout(
    val surface: WidgetSurface,
    val hostAppKey: String? = null,
    val stackId: String? = null,
    val stackOrder: Int = 0,
    val heightDp: Int,
    val savedLabel: String,
    val fullWidth: Boolean = false,
    val sortOrder: Int = 0,
    val fillsScreen: Boolean = false,
    val replacesClock: Boolean = false,
)
