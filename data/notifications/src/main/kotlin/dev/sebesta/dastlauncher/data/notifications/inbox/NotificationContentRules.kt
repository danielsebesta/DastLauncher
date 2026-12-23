package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProgressReport

internal fun IncomingNotification.isDropped(
    ownPackageName: String,
    unavailableProfileIds: Set<String>,
): Boolean = blocked(ownPackageName, unavailableProfileIds) || !content.hasVisibleContent() || flags.mediaSession

internal fun NotificationContent.hasVisibleContent(): Boolean =
    hasText() || hasMessage() || lines.isNotEmpty() || hasOwnLayout || progress?.isPresent() == true

internal fun ProgressReport.isPresent(): Boolean = max > 0 || indeterminate || progressStyle

internal fun ProgressReport.determinateFraction(): Float? =
    if (max > 0 && current in 0..max) current.toFloat() / max.toFloat() else null

private fun IncomingNotification.blocked(
    ownPackageName: String,
    unavailableProfileIds: Set<String>,
): Boolean = app.packageName == ownPackageName || app.suspended || app.profile.id in unavailableProfileIds

private fun NotificationContent.hasText(): Boolean = title.isNotBlank() || body.isNotBlank() || bigText.isNotBlank()

private fun NotificationContent.hasMessage(): Boolean = messages.any { it.text.isNotBlank() || it.attachment != null }
