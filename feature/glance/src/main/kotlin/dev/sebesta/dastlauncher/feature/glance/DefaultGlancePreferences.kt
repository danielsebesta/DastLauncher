package dev.sebesta.dastlauncher.feature.glance

import javax.inject.Inject

/** What the header runs with until the settings screen can change it: both taps open the system apps. */
internal class DefaultGlancePreferences @Inject constructor() : GlancePreferences {
    override val clockTapTarget: GlanceTapTarget = GlanceTapTarget.SystemDefault
    override val dateTapTarget: GlanceTapTarget = GlanceTapTarget.SystemDefault
}
