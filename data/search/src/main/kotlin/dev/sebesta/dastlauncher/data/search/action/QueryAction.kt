package dev.sebesta.dastlauncher.data.search.action

sealed interface QueryAction {
    data class SetAlarm(val hour: Int, val minute: Int, val label: String? = null) : QueryAction

    data class SetTimer(val durationSeconds: Long, val label: String? = null) : QueryAction

    data class Flashlight(val on: Boolean?) : QueryAction

    data class DoNotDisturb(val on: Boolean?, val durationMinutes: Int? = null) : QueryAction

    data class Call(val target: String) : QueryAction
}
