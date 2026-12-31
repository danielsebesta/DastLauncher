package dev.sebesta.dastlauncher.core.model

fun ModeSchedule.minutesUntilEnd(day: Int, minute: Int): Int? {
    if (!covers(day, minute)) return null
    val untilEnd = Math.floorMod(endMinute - minute, ModeSchedule.MINUTES_PER_DAY)
        .let { if (it == 0) ModeSchedule.MINUTES_PER_DAY else it }
    val endsToday = minute + untilEnd < ModeSchedule.MINUTES_PER_DAY
    val endDay = if (endsToday) day else day % ModeSchedule.SUNDAY + 1
    return untilEnd.takeUnless { covers(endDay, endMinute) }
}
