package dev.sebesta.dastlauncher.data.shortcuts

enum class PinSheetVariant {
    Confirm,

    AlreadyInFavourites,

    CannotAddAnymore,

    PrivateSpaceRefused,
}

data class PinSheet(
    val variant: PinSheetVariant,
    val kind: PinRequestKind,
    val label: String,
    val requestingAppLabel: String,
    val profileKind: PinProfileKind,
) {
    override fun toString(): String = "PinSheet(variant=$variant, kind=$kind)"
}
