package dev.sebesta.dastlauncher.data.backup

data class BackupMode(
    val id: String,
    val name: String,
    val favourites: List<AppReference> = emptyList(),
    val hidden: List<AppReference> = emptyList(),
    val scheduleDays: List<Int>? = null,
    val scheduleStartMinute: Int? = null,
    val scheduleEndMinute: Int? = null,
    val followsDoNotDisturb: Boolean = false,
    val background: String? = null,
    val monochrome: Boolean = false,
    val nfcTagId: String? = null,
) {
    override fun toString(): String =
        "BackupMode(favourites=${favourites.size}, hidden=${hidden.size}, scheduled=${scheduleDays != null}, " +
            "followsDoNotDisturb=$followsDoNotDisturb, nfc=${nfcTagId != null})"
}
