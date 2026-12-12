package dev.sebesta.dastlauncher.data.icons.resolve

/**
 * The 31 drawables a calendar app publishes on its launcher activity.
 *
 * The caller reads the array from [METADATA_NAME]. This module only decides whether that series
 * is used. A pack the user ordered wins over it.
 */
internal data class AppCalendarSeries(
    val prefix: String,
    val drawableNames: Set<String>,
) {
    companion object {
        const val METADATA_NAME = "com.teslacoilsw.launcher.calendarIconArray"
    }
}
