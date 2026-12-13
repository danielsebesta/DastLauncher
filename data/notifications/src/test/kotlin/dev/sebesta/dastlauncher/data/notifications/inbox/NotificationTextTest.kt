package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.model.SheetEntry
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * Notifications spec rule 36: every type that holds notification, media or contact content prints a type name and
 * counts, never the content, so nothing of it reaches a log line, an exception message or a test-failure message.
 */
class NotificationTextTest {
    private val privateProfile = sampleProfile(id = "private", kind = ProfileKind.PRIVATE)
    private val secretApp = sampleApp(packageName = "com.$SENTINEL", label = SENTINEL, profile = privateProfile)
    private val content = NotificationContent(
        title = SENTINEL,
        body = SENTINEL,
        bigText = SENTINEL,
        messages = listOf(ConversationLine(sender = SENTINEL, text = SENTINEL)),
    )

    @Test
    fun notificationContentPrintsNoText() {
        assertRedacted(content)
    }

    @Test
    fun conversationLinePrintsNoSenderOrMessage() {
        assertRedacted(ConversationLine(sender = SENTINEL, text = SENTINEL))
    }

    @Test
    fun incomingNotificationPrintsNoTextAndNoKey() {
        assertRedacted(sampleNotification(key = SENTINEL, app = secretApp, content = content))
    }

    @Test
    fun appTargetPrintsNoPackageOrLabel() {
        assertRedacted(secretApp)
    }

    @Test
    fun homePreviewPrintsNoPreviewText() {
        assertRedacted(
            HomePreview(
                key = SENTINEL,
                packageName = "com.$SENTINEL",
                profile = privateProfile,
                text = SENTINEL,
                postedAtMillis = 1L,
            ),
        )
    }

    @Test
    fun sheetEntryPrintsNoTitleOrBody() {
        assertRedacted(
            SheetEntry(
                key = SENTINEL,
                title = SENTINEL,
                body = SENTINEL,
                postedAtMillis = 1L,
                clearable = true,
                progress = null,
            ),
        )
    }

    @Test
    fun appSheetPrintsNoPackage() {
        assertRedacted(
            AppSheet(
                packageName = "com.$SENTINEL",
                profile = privateProfile,
                primary = emptyList(),
                silent = emptyList(),
            ),
        )
    }

    @Test
    fun badgeCountPrintsNoPackage() {
        assertRedacted(
            BadgeCount(packageName = "com.$SENTINEL", profile = privateProfile, count = 2, exceedsCap = false),
        )
    }

    @Test
    fun mediaTrackPrintsNoTitleOrArtist() {
        assertRedacted(
            MediaTrack(
                title = SENTINEL,
                artist = SENTINEL,
                trackKey = SENTINEL,
                artwork = ArtworkOffer(uri = "content://$SENTINEL"),
            ),
        )
    }

    @Test
    fun mediaCardPrintsNoTrackOrApp() {
        assertRedacted(
            MediaCard(
                sessionId = SENTINEL,
                packageName = "com.$SENTINEL",
                profile = privateProfile,
                phase = PlaybackPhase.PLAYING,
                title = SENTINEL,
                artist = SENTINEL,
                artwork = MediaArtwork(contentUri = "content://$SENTINEL"),
            ),
        )
    }

    @Test
    fun incomingMediaSessionPrintsNoIdPackageOrTrack() {
        assertRedacted(
            sampleSession(
                id = SENTINEL,
                packageName = "com.$SENTINEL",
                profile = privateProfile,
                track = MediaTrack(title = SENTINEL, artist = SENTINEL),
            ),
        )
    }

    @Test
    fun mediaArtworkPrintsNoUri() {
        assertRedacted(MediaArtwork(contentUri = "content://$SENTINEL", inline = true))
    }

    @Test
    fun artworkOfferPrintsNoUri() {
        assertRedacted(ArtworkOffer(uri = "content://$SENTINEL", inlineBitmap = true))
    }

    @Test
    fun resolvedArtworkPrintsNoUri() {
        assertRedacted(ResolvedArtwork(contentUri = "content://$SENTINEL", inline = true))
    }

    private fun assertRedacted(model: Any) = assertFalse(model.toString().contains(SENTINEL))

    private companion object {
        const val SENTINEL = "SENTINEL-LEAK"
    }
}
