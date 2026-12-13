package dev.sebesta.dastlauncher.data.notifications.model

/** One app-sheet card. Silent entries are listed separately by [AppSheet]. */
data class SheetEntry(
    val key: String,
    val title: String,
    val body: String,
    val postedAtMillis: Long,
    val clearable: Boolean,
    val progress: ProgressReport?,
    val actions: List<SheetAction> = emptyList(),
    val reply: SheetReply? = null,
) {
    /** Notifications spec rule 36: the card's title and body are notification content, so only lengths are printed. */
    override fun toString(): String =
        "SheetEntry(keyHash=${key.hashCode()}, titleChars=${title.length}, bodyChars=${body.length}, " +
            "clearable=$clearable, actions=${actions.size}, hasReply=${reply != null})"
}
