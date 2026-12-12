package dev.sebesta.dastlauncher.core.pins

/**
 * Facts about an incoming pin request that the confirmation UI needs.
 * Platform types stay outside this module; the host maps them here.
 */
data class PinRequest(
    val kind: PinRequestKind,
    val packageName: String,
    val itemId: String,
    val profileKind: PinProfileKind,
    val profileSerial: Long,
    val label: String,
    val requestingAppLabel: String,
)
