package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeBackground
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ModeSchedule
import dev.sebesta.dastlauncher.core.model.ProfileKind

internal val LauncherModeSaver: Saver<LauncherMode?, Any> = listSaver(
    save = { mode ->
        if (mode == null) {
            emptyList()
        } else {
            listOf(
                mode.id,
                mode.name,
                mode.wallpaperRef,
                mode.nfcTagId,
                mode.schedule?.let { (it.days.sorted() + it.startMinute + it.endMinute).joinToString(",") },
                mode.favourites.saved(),
                mode.hidden.saved(),
                mode.followsDoNotDisturb.toString(),
                mode.background.name,
                mode.monochrome.toString(),
            )
        }
    },
    restore = { saved ->
        if (saved.isEmpty()) {
            null
        } else {
            val (id, name, wallpaper, tag, schedule) = saved
            LauncherMode(
                id = id.orEmpty(),
                name = name.orEmpty(),
                wallpaperRef = wallpaper,
                nfcTagId = tag,
                schedule = schedule?.schedule(),
                favourites = saved[FAVOURITES].entries(),
                hidden = saved[HIDDEN].entries(),
                followsDoNotDisturb = saved[DO_NOT_DISTURB].toBoolean(),
                background = ModeBackground.fromStored(saved.getOrNull(BACKGROUND)),
                monochrome = saved.getOrNull(MONOCHROME).toBoolean(),
            )
        }
    },
)

private fun List<ModeEntry>.saved(): String =
    joinToString("\n") { "${it.packageName}/${it.activityName}/${it.profileKind.name}" }

private fun String?.entries(): List<ModeEntry> = orEmpty().lines().filter { it.isNotEmpty() }.map { line ->
    val (packageName, activityName, profile) = line.split('/')
    ModeEntry(packageName, activityName, ProfileKind.valueOf(profile))
}

private fun String.schedule(): ModeSchedule {
    val numbers = split(',').map(String::toInt)
    return ModeSchedule(
        days = numbers.dropLast(2).toSet(),
        startMinute = numbers[numbers.lastIndex - 1],
        endMinute = numbers.last(),
    )
}

private const val FAVOURITES = 5
private const val HIDDEN = 6
private const val DO_NOT_DISTURB = 7
private const val BACKGROUND = 8
private const val MONOCHROME = 9
