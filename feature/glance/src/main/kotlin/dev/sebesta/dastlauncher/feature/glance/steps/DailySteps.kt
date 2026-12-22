package dev.sebesta.dastlauncher.feature.glance.steps

import java.time.LocalDate

internal data class DailySteps(val date: LocalDate, val count: Long) {
    override fun toString(): String = "DailySteps(date=$date)"
}
