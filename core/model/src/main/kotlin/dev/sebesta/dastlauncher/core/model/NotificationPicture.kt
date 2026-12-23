package dev.sebesta.dastlauncher.core.model

data class NotificationPicture(
    val notificationKey: String,
    val kind: NotificationPictureKind,
    val identity: Long,
) {
    override fun toString(): String = "NotificationPicture(keyHash=${notificationKey.hashCode()}, kind=$kind)"
}
