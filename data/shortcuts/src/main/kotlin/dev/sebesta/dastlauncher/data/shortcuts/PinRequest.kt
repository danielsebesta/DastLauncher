package dev.sebesta.dastlauncher.data.shortcuts

internal data class PinRequest(
    val kind: PinRequestKind,
    val packageName: String,
    val itemId: String,
    val profileKind: PinProfileKind,
    val profileSerial: Long,
    val label: String,
    val requestingAppLabel: String,
) {
    override fun toString(): String = "PinRequest(kind=$kind, profileKind=$profileKind)"
}
