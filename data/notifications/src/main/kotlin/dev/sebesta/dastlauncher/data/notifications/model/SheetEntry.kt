package dev.sebesta.dastlauncher.data.notifications.model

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
    override fun toString(): String =
        "SheetEntry(keyHash=${key.hashCode()}, titleChars=${title.length}, bodyChars=${body.length}, " +
            "clearable=$clearable, actions=${actions.size}, hasReply=${reply != null}, " +
            "hasLockScreenTitle=${lockScreenTitle != null}, hasLockScreenText=${lockScreenText != null})"
}
