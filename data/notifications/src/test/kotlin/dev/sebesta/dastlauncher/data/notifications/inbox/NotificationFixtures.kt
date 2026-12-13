package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef

internal const val OWN_PACKAGE = "dev.sebesta.dastlauncher"

internal fun notificationStore(
    settings: NotificationSettings = NotificationSettings(),
): NotificationStore = NotificationStore(OWN_PACKAGE, settings)

internal fun sampleProfile(
    id: String = "personal",
    kind: ProfileKind = ProfileKind.PERSONAL,
): ProfileRef = ProfileRef(id = id, kind = kind)

internal fun sampleApp(
    packageName: String = "dev.example.chat",
    label: String = "Chat",
    profile: ProfileRef = sampleProfile(),
    suspended: Boolean = false,
): AppTarget = AppTarget(
    packageName = packageName,
    label = label,
    profile = profile,
    suspended = suspended,
)

internal fun sampleNotification(
    key: String = "n1",
    app: AppTarget = sampleApp(),
    postedAtMillis: Long = 1L,
    content: NotificationContent = NotificationContent(title = "Hello", body = "There"),
    ranking: NotificationRanking = NotificationRanking(importance = NotificationImportance.DEFAULT),
    flags: NotificationFlags = NotificationFlags(),
): IncomingNotification = IncomingNotification(
    key = key,
    app = app,
    postedAtMillis = postedAtMillis,
    content = content,
    ranking = ranking,
    flags = flags,
)

internal fun sampleSession(
    id: String = "session",
    phase: PlaybackPhase = PlaybackPhase.PLAYING,
    listOrder: Int = 0,
    track: MediaTrack = MediaTrack(title = "Track", artist = "Artist"),
    profile: ProfileRef = sampleProfile(),
    packageName: String = "dev.example.music",
): IncomingMediaSession = IncomingMediaSession(
    id = id,
    packageName = packageName,
    profile = profile,
    phase = phase,
    listOrder = listOrder,
    track = track,
)
