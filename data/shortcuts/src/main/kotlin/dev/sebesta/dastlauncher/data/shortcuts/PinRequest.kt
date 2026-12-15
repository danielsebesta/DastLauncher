package dev.sebesta.dastlauncher.data.shortcuts

/**
 * Facts about an incoming pin request that the confirmation UI needs.
 * Platform types stay outside this module; the host maps them here.
 */
internal data class PinRequest(
    val kind: PinRequestKind,
    val packageName: String,
    val itemId: String,
    val profileKind: PinProfileKind,
    val profileSerial: Long,
    val label: String,
    val requestingAppLabel: String,
) {
    /** The labels can name a Private Space app, so only the kind and the profile are printed. */
    override fun toString(): String = "PinRequest(kind=$kind, profileKind=$profileKind)"
}
