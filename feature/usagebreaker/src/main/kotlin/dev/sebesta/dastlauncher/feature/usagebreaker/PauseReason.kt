package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.annotation.StringRes

enum class PauseReason(
    @param:StringRes internal val title: Int,
    @param:StringRes internal val finished: Int,
    @param:StringRes internal val goOn: Int,
    @param:StringRes internal val stay: Int,
) {
    OpenApp(
        title = R.string.usagebreaker_title,
        finished = R.string.usagebreaker_finished,
        goOn = R.string.usagebreaker_open,
        stay = R.string.usagebreaker_not_now,
    ),
    LeaveMode(
        title = R.string.usagebreaker_leave_title,
        finished = R.string.usagebreaker_leave_finished,
        goOn = R.string.usagebreaker_leave,
        stay = R.string.usagebreaker_stay,
    ),
}
