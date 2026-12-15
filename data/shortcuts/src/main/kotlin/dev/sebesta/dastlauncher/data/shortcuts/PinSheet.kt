package dev.sebesta.dastlauncher.data.shortcuts

/** What the confirmation sheet shows for the pending request. */
enum class PinSheetVariant {
    /** Asks whether to add the item. */
    Confirm,

    /** The shortcut is already a favourite; nothing is added. */
    AlreadyInFavourites,

    /** The request lapsed or the system refused it; nothing is stored. */
    CannotAddAnymore,

    /** The request comes from Private Space, which is never accepted (nothing about private apps is stored). */
    PrivateSpaceRefused,
}

/** The pending request as the sheet draws it. The labels are in memory only and are left out of `toString()`. */
data class PinSheet(
    val variant: PinSheetVariant,
    val kind: PinRequestKind,
    val label: String,
    val requestingAppLabel: String,
    val profileKind: PinProfileKind,
) {
    override fun toString(): String = "PinSheet(variant=$variant, kind=$kind)"
}
