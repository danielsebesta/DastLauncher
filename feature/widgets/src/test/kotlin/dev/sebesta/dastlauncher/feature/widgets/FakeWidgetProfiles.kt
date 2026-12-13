package dev.sebesta.dastlauncher.feature.widgets

import android.os.Process
import android.os.UserHandle
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetProfiles

internal class FakeWidgetProfiles : WidgetProfiles {
    override fun hostable(): List<UserHandle> = listOf(Process.myUserHandle())

    override fun kindOf(profile: UserHandle): WidgetProfileKind = WidgetProfileKind.Personal

    override fun serialOf(profile: UserHandle): Long? = 0L
}
