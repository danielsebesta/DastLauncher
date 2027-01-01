package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.ui.graphics.vector.ImageVector
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeBackground
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ModeSchedule
import dev.sebesta.dastlauncher.feature.settings.R
import java.time.DayOfWeek

internal enum class ModeStarter(
    @param:StringRes val title: Int,
    val icon: ImageVector,
    private val schedule: ModeSchedule?,
    private val calm: Boolean = false,
) {
    Detox(
        title = R.string.settings_modes_scene_detox,
        icon = Icons.Outlined.SelfImprovement,
        schedule = null,
        calm = true,
    ),
    Work(
        title = R.string.settings_modes_scene_work,
        icon = Icons.Outlined.Schedule,
        schedule = ModeSchedule(
            days = (DayOfWeek.MONDAY.value..DayOfWeek.FRIDAY.value).toSet(),
            startMinute = 9 * MINUTES_IN_HOUR,
            endMinute = 17 * MINUTES_IN_HOUR,
        ),
    ),
    Evening(
        title = R.string.settings_modes_scene_evening,
        icon = Icons.Outlined.Bedtime,
        schedule = ModeSchedule(
            days = DayOfWeek.entries.map { it.value }.toSet(),
            startMinute = 20 * MINUTES_IN_HOUR,
            endMinute = 23 * MINUTES_IN_HOUR,
        ),
    ),
    ;

    fun draft(id: String, name: String, hidden: List<ModeEntry> = emptyList()): LauncherMode =
        LauncherMode(
            id = id,
            name = name,
            hidden = hidden,
            schedule = schedule,
            background = if (calm) ModeBackground.Black else ModeBackground.Wallpaper,
            monochrome = calm,
        )
}

private const val MINUTES_IN_HOUR = 60
