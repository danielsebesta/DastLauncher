package dev.sebesta.dastlauncher.data.notifications.model

/**
 * One app-sheet card. Silent entries are listed separately by [AppSheet].
 *
 * @property lockScreenTitle the title the system itself would show for this notification on a lock screen: the title of
 *   a public notification, the title of the public version a private one supplies, and null for a secret one or a
 *   private one without a public version. Surfaces that summarise notifications outside the app's own popup show only
 *   this, never [title] (notifications spec §2.9).
 * @property lockScreenText the one-line text a lock screen would show under that title, by the same rule: the newest
 *   message or the text of a public notification, the public version's text for a private one, and null for a secret
 *   one, a system-redacted one or a private one without a public version.
 */
data class SheetEntry(
    val key: String,
    val title: String,
    val body: String,
    val postedAtMillis: Long,
    val clearable: Boolean,
    val progress: ProgressReport?,
    val actions: List<SheetAction> = emptyList(),
    val reply: SheetReply? = null,
    val lockScreenTitle: String? = null,
    val lockScreenText: String? = null,
) {
    /** Notifications spec rule 36: the card's title and body are notification content, so only lengths are printed. */
    override fun toString(): String =
        "SheetEntry(keyHash=${key.hashCode()}, titleChars=${title.length}, bodyChars=${body.length}, " +
            "clearable=$clearable, actions=${actions.size}, hasReply=${reply != null}, " +
            "hasLockScreenTitle=${lockScreenTitle != null}, hasLockScreenText=${lockScreenText != null})"
}
