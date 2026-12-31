package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.annotation.StringRes

enum class PauseReason(
    @param:StringRes internal val title: Int,
    @param:StringRes internal val finished: Int,
    @param:StringRes internal val message: Int,
    @param:StringRes internal val progress: Int,
    @param:StringRes internal val goOn: Int,
) {
    OpenApp(
        title = R.string.usagebreaker_title,
        finished = R.string.usagebreaker_finished,
        message = R.string.usagebreaker_message,
        progress = R.string.usagebreaker_progress,
        goOn = R.string.usagebreaker_open_anyway,
    ),
    LeaveMode(
        title = R.string.usagebreaker_leave_title,
        finished = R.string.usagebreaker_leave_finished,
        message = R.string.usagebreaker_leave_message,
        progress = R.string.usagebreaker_leave_progress,
        goOn = R.string.usagebreaker_leave_anyway,
    ),
}
