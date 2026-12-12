package dev.sebesta.dastlauncher.core.pins

/** Presentation for the pin confirmation bottom sheet while a request is pending. */
sealed interface PinConfirmationSheet {
    val request: PinRequest

    data class ConfirmAdd(
        override val request: PinRequest,
        val widgetDestination: WidgetPinDestination?,
    ) : PinConfirmationSheet

    data class AlreadyInFavourites(
        override val request: PinRequest,
    ) : PinConfirmationSheet

    data class CannotAddAnymore(
        override val request: PinRequest,
    ) : PinConfirmationSheet

    data class PrivateSpaceRefused(
        override val request: PinRequest,
    ) : PinConfirmationSheet
}
