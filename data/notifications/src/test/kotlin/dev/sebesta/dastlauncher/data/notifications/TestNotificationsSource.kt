package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

internal fun testNotificationsSource(
    settings: LauncherSettingsStore = FakeLauncherSettingsStore(),
    appIndex: AppIndexRepository = FakeAppIndexRepository(),
) = InMemoryRowNotificationsSource(
    NotificationStore("dev.sebesta.dastlauncher"),
    settings,
    appIndex,
    NotificationPictureCache(),
    NotificationIntentHandlerRegistration(),
    CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
    StoredNotificationRules(settings, appIndex, FakeQuietDelivery(enabled = false)),
)
