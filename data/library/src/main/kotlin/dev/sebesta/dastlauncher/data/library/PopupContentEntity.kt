package dev.sebesta.dastlauncher.data.library

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "popup_content")
internal data class PopupContentEntity(
    @PrimaryKey val identity: String,
    val packageName: String,
    val activityClass: String,
    val profile: String,
    /** The hidden blocks, comma-joined in enum order so the stored text is stable. */
    val hidden: String,
)

internal fun PopupContentEntity.toPopupContentOverride(): PopupContentOverride = PopupContentOverride(
    key = AppKey(
        packageName = packageName,
        activityClass = activityClass,
        profile = parseProfile(profile),
    ),
    hidden = hidden.split(',').filter { it.isNotBlank() }.map(::popupContentBlock).toSet(),
)

internal fun AppKey.toPopupContentEntity(identity: String, hidden: Set<PopupContentBlock>): PopupContentEntity =
    PopupContentEntity(
        identity = identity,
        packageName = packageName,
        activityClass = activityClass,
        profile = checkNotNull(profile.stored()),
        hidden = PopupContentBlock.entries.filter { it in hidden }.joinToString(",") { it.name },
    )

private fun popupContentBlock(stored: String): PopupContentBlock = when (stored) {
    PopupContentBlock.Widget.name -> PopupContentBlock.Widget
    PopupContentBlock.Notifications.name -> PopupContentBlock.Notifications
    PopupContentBlock.Shortcuts.name -> PopupContentBlock.Shortcuts
    else -> error("Unexpected popup content block $stored")
}
