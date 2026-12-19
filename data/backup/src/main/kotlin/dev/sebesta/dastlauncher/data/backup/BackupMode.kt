package dev.sebesta.dastlauncher.data.backup

/**
 * One launcher mode as a backup carries it. There is deliberately no
 * wallpaper reference and no NFC tag id field: a content URI may not exist
 * or may name a private file on the other device, and a tag id identifies
 * hardware the other device does not have, so neither can be written even
 * by a buggy caller. Entries name personal or work apps only; a private
 * entry has no [ProfileKind] here and is dropped at decode, fail-closed.
 *
 * @param scheduleDays ISO day numbers 1..7, or null when unscheduled. The
 * three schedule fields are all present or all absent; a partial schedule
 * is dropped at decode, never guessed.
 */
data class BackupMode(
    val id: String,
    val name: String,
    val favourites: List<AppReference> = emptyList(),
    val hidden: List<AppReference> = emptyList(),
    val scheduleDays: List<Int>? = null,
    val scheduleStartMinute: Int? = null,
    val scheduleEndMinute: Int? = null,
) {
    // Redacted: the mode name and entry packages never reach a log line.
    override fun toString(): String =
        "BackupMode(favourites=${favourites.size}, hidden=${hidden.size}, scheduled=${scheduleDays != null})"
}
