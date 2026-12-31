package dev.sebesta.dastlauncher.core.model

fun List<LauncherMode>.minutesUntilScheduleLeaves(modeId: String, day: Int, minute: Int): Int? {
    var passed = 0
    while (passed < ModeSchedule.MINUTES_PER_DAY) {
        val at = minute + passed
        val step = ModeTriggers.minutesUntilNextBoundary(this, dayAfter(day, at), at % ModeSchedule.MINUTES_PER_DAY)
        passed += step ?: return null
        val next = minute + passed
        val scheduled = LauncherModes.active(
            modes = this,
            day = dayAfter(day, next),
            minute = next % ModeSchedule.MINUTES_PER_DAY,
        )
        if (scheduled.mode?.id != modeId) return passed.takeIf { it <= ModeSchedule.MINUTES_PER_DAY }
    }
    return null
}

private fun dayAfter(day: Int, minutes: Int): Int =
    (day - 1 + minutes / ModeSchedule.MINUTES_PER_DAY) % ModeSchedule.SUNDAY + 1
