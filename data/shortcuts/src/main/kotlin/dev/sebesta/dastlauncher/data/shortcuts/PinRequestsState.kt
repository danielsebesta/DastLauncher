package dev.sebesta.dastlauncher.data.shortcuts

internal data class PinRequestsState(
    val holdsHomeRole: Boolean,
    val sheet: PinConfirmationSheet?,
) {
    companion object {
        fun initial(holdsHomeRole: Boolean): PinRequestsState = PinRequestsState(
            holdsHomeRole = holdsHomeRole,
            sheet = null,
        )
    }
}
