package dev.sebesta.dastlauncher.data.shortcuts

/**
 * In-memory pin-request state. Without the home role the system does not deliver requests and nothing is kept here.
 */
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
