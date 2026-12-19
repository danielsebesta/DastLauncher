package dev.sebesta.dastlauncher.feature.glance

sealed interface GlanceTapAction {
    data object Nothing : GlanceTapAction

    data object OpenClockApp : GlanceTapAction

    data object OpenCalendar : GlanceTapAction

    data object OpenSearch : GlanceTapAction

    data object LockScreen : GlanceTapAction

    data class OpenApp(
        val packageName: String,
        val activityName: String? = null,
    ) : GlanceTapAction

    companion object {
        val ClockDefault: GlanceTapAction = OpenClockApp

        val DateDefault: GlanceTapAction = OpenCalendar
    }
}
