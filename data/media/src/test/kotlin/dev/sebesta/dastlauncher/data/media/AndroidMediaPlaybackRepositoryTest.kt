package dev.sebesta.dastlauncher.data.media

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.PlaybackState
import androidx.core.graphics.createBitmap
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.PackageChange
import dev.sebesta.dastlauncher.data.apps.PendingIntentOpener
import dev.sebesta.dastlauncher.data.apps.ProfilePauseResult
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class AndroidMediaPlaybackRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val listener = ComponentName("dev.sebesta.dastlauncher", "Listener")
    private val provider = FakeListenerProvider(listener)
    private val gateway = FakeGateway()
    private val index = FakeAppIndexRepository()
    private val dismissed = FakeDismissedPlayersStore()
    private val apps = FakeAppLauncher()
    private val openedScreens = mutableListOf<Pair<PendingIntent, SourceBounds?>>()
    private var playerScreenOpens = true
    private val pendingIntents = PendingIntentOpener { intent, bounds ->
        openedScreens += intent to bounds
        playerScreenOpens
    }
    private var now = Instant.parse("2026-01-01T12:00:00Z")

    private fun repository(scope: CoroutineScope) = AndroidMediaPlaybackRepository(
        context = context,
        listenerProvider = provider,
        appIndex = index,
        gateway = gateway,
        playerOpener = PlayerOpener(context, index, apps, pendingIntents),
        dismissedPlayers = dismissed,
        scope = scope,
        clock = { now },
    )

    private fun playing(packageName: String, title: String, key: String = packageName) =
        FakeSessionController(packageName, key).apply {
            playback = playbackState(PlaybackState.STATE_PLAYING)
            media = mediaMetadata(title)
        }

    @Test
    fun noListenerAccessKeepsTheCardEmpty() = runTest {
        provider.component = null
        gateway.controllers = listOf(playing("music.app", "Song"))

        val repository = repository(backgroundScope)
        repository.refresh()

        assertNull(repository.card.value)
        assertEquals(0, gateway.controllersCalls)
        assertEquals(0, gateway.watchCalls)
    }

    @Test
    fun aPlayingSessionShowsTheCard() = runTest {
        val controller = playing("music.app", "Song")
        gateway.controllers = listOf(controller)

        val repository = repository(backgroundScope)
        repository.refresh()

        val card = repository.card.value
        assertNotNull(card)
        assertEquals("Song", card!!.title)
        assertEquals("Artist", card.artist)
        assertEquals("music.app", card.packageName)
        assertTrue(card.transport.isPlaying)
        assertTrue(controller.callbacks.isNotEmpty())
    }

    @Test
    fun playPauseFollowsThePlaybackState() = runTest {
        val controller = playing("music.app", "Song")
        gateway.controllers = listOf(controller)
        val repository = repository(backgroundScope)
        repository.refresh()

        repository.playPause()
        assertEquals(listOf("pause"), controller.transport.calls)

        controller.emitPlayback(playbackState(PlaybackState.STATE_PAUSED))
        assertNotNull(repository.card.value)
        repository.playPause()
        assertEquals(listOf("pause", "play"), controller.transport.calls)
    }

    @Test
    fun theCardHidesWhenPlaybackStops() = runTest {
        val controller = playing("music.app", "Song")
        gateway.controllers = listOf(controller)
        val repository = repository(backgroundScope)
        repository.refresh()
        assertNotNull(repository.card.value)

        controller.emitPlayback(playbackState(PlaybackState.STATE_STOPPED))

        assertNull(repository.card.value)
    }

    @Test
    fun aPausedSessionStaysForFifteenMinutesThenLeaves() = runTest {
        val scope = TestScope(StandardTestDispatcher(testScheduler))
        val controller = playing("music.app", "Song")
        gateway.controllers = listOf(controller)
        val repository = repository(scope)
        repository.refresh()

        controller.emitPlayback(playbackState(PlaybackState.STATE_PAUSED))
        assertNotNull(repository.card.value)

        now = now.plus(16, ChronoUnit.MINUTES)
        advanceTimeBy(16.minutes + 1.minutes)
        runCurrent()

        assertNull(repository.card.value)
    }

    @Test
    fun hidingTheCardKeepsPlayingAndALaterTrackBringsItBack() = runTest {
        val controller = playing("music.app", "Song")
        gateway.controllers = listOf(controller)
        val repository = repository(backgroundScope)
        repository.refresh()

        repository.hideCard()
        assertNull(repository.card.value)
        assertTrue(controller.transport.calls.isEmpty())

        controller.emitPlayback(playbackState(PlaybackState.STATE_PLAYING))
        assertNull(repository.card.value)

        controller.emitMetadata(mediaMetadata("Next Song"))
        assertNotNull(repository.card.value)
    }

    @Test
    fun hidingOnlyHidesTheVisibleSession() = runTest {
        val first = playing("a.app", "First", key = "a")
        val second = playing("b.app", "Second", key = "b")
        gateway.controllers = listOf(first, second)
        val repository = repository(backgroundScope)
        repository.refresh()

        repository.hideCard()
        assertEquals("Second", repository.card.value?.title)
    }

    @Test
    fun aSessionThatLeavesTheActiveSetHidesTheCard() = runTest {
        val controller = playing("music.app", "Song")
        gateway.controllers = listOf(controller)
        val repository = repository(backgroundScope)
        repository.refresh()
        assertNotNull(repository.card.value)

        gateway.controllers = emptyList()
        repository.refresh()

        assertNull(repository.card.value)
        assertTrue(controller.callbacks.isEmpty())
    }

    @Test
    fun aPlayerThatPausesAndDropsItsSessionTogetherKeepsTheCard() = runTest {
        val controller = playing("video.app", "Clip")
        gateway.controllers = listOf(controller)
        val repository = repository(backgroundScope)
        repository.refresh()
        assertNotNull(repository.card.value)

        controller.playback = playbackState(PlaybackState.STATE_PAUSED)
        gateway.controllers = emptyList()
        repository.refresh()

        assertEquals("Clip", repository.card.value?.title)
    }

    @Test
    fun dismissingPausesAndHidesTheCardUntilAnotherTrackPlays() = runTest {
        val controller = playing("music.app", "Song")
        gateway.controllers = listOf(controller)
        val repository = repository(backgroundScope)
        repository.refresh()

        repository.dismissCard()

        assertEquals(listOf("pause"), controller.transport.calls)
        assertNull(repository.card.value)

        controller.emitPlayback(playbackState(PlaybackState.STATE_PAUSED))
        assertNull(repository.card.value)

        controller.emitPlayback(playbackState(PlaybackState.STATE_PLAYING))
        assertNull(repository.card.value)

        controller.emitMetadata(mediaMetadata("Next Song"))
        assertEquals("Next Song", repository.card.value?.title)
    }

    @Test
    fun aDismissedPlayerThatComesBackPausedStaysHidden() = runTest {
        val repository = repository(backgroundScope)
        repository.dismissPlaying(playing("music.app", "Song", key = "first"))

        gateway.controllers = emptyList()
        repository.refresh()
        val returned = playing("music.app", "Song", key = "second").apply {
            playback = playbackState(PlaybackState.STATE_PAUSED)
        }
        gateway.controllers = listOf(returned)
        repository.refresh()
        assertNull(repository.card.value)

        returned.emitPlayback(playbackState(PlaybackState.STATE_PLAYING))
        assertEquals("Song", repository.card.value?.title)
    }

    @Test
    fun aDismissedPlayerStaysHiddenAfterTheLauncherRestarts() = runTest {
        listMusicApp()
        val controller = playing("music.app", "Song")
        dismissInNewRepository(controller)
        controller.emitPlayback(playbackState(PlaybackState.STATE_PAUSED))
        assertEquals(setOf("music.app"), dismissed.players)

        val restarted = repository(backgroundScope)
        runCurrent()
        assertNull(restarted.card.value)

        controller.emitPlayback(playbackState(PlaybackState.STATE_PLAYING))
        assertEquals("Song", restarted.card.value?.title)
        assertEquals(emptySet<String>(), dismissed.players)
    }

    @Test
    fun aPlayerStartedWhileTheLauncherWasAwayIsShown() = runTest {
        listMusicApp()
        dismissed.players = setOf("music.app")
        gateway.controllers = listOf(playing("music.app", "Song"))
        val repository = repository(backgroundScope)
        runCurrent()

        assertEquals("Song", repository.card.value?.title)
        assertEquals(emptySet<String>(), dismissed.players)
    }

    @Test
    fun nothingIsStoredOrForgottenBeforeTheAppsAreKnown() = runTest {
        dismissed.players = setOf("radio.app")
        dismissInNewRepository(playing("music.app", "Song"))

        assertEquals(setOf("radio.app"), dismissed.players)
    }

    @Test
    fun aPlayerMissingFromTheAppListIsNotStored() = runTest {
        listMusicApp()
        dismissInNewRepository(playing("secret.app", "Song"))

        assertEquals(emptySet<String>(), dismissed.players)
    }

    @Test
    fun aPlayerFromPrivateSpaceIsNotStoredAndAnOldRecordOfItIsRemoved() = runTest {
        listMusicApp()
        dismissed.players = setOf("music.app")
        val inPrivateSpace = index.indexFlow.value.entries.map { it.copy(profileKind = ProfileKind.Private) }
        index.indexFlow.value = index.indexFlow.value.copy(
            sections = emptyList(),
            privateSpace = PrivateSpace(
                serial = 1,
                isLocked = false,
                isHiddenWhenLocked = false,
                entries = inPrivateSpace,
            ),
        )
        dismissInNewRepository(playing("music.app", "Song"))

        assertEquals(emptySet<String>(), dismissed.players)
    }

    @Test
    fun aFailedWriteIsTriedAgain() = runTest {
        listMusicApp()
        dismissed.failing = true
        val repository = dismissInNewRepository(playing("music.app", "Song"))
        dismissed.failing = false
        repository.refresh()

        assertEquals(setOf("music.app"), dismissed.players)
    }

    @Test
    fun aFailedReadDoesNotEraseWhatWasStored() = runTest {
        listMusicApp()
        dismissed.players = setOf("radio.app")
        dismissed.failing = true
        val repository = repository(backgroundScope)
        runCurrent()
        dismissed.failing = false
        repository.dismissPlaying(playing("music.app", "Song"))

        assertEquals(setOf("radio.app", "music.app"), dismissed.players)
    }

    private fun TestScope.dismissInNewRepository(controller: FakeSessionController): AndroidMediaPlaybackRepository =
        repository(backgroundScope).also {
            runCurrent()
            it.dismissPlaying(controller)
        }

    @Test
    fun aCardDismissedWhilePausedReturnsWithTheNextTrack() = runTest {
        val controller = playing("music.app", "Song")
        gateway.controllers = listOf(controller)
        val repository = repository(backgroundScope)
        repository.refresh()
        controller.emitPlayback(playbackState(PlaybackState.STATE_PAUSED))
        repository.dismissCard()
        assertNull(repository.card.value)

        controller.emitPlayback(playbackState(PlaybackState.STATE_PLAYING))
        assertNull(repository.card.value)

        controller.emitMetadata(mediaMetadata("Next Song"))
        assertEquals("Next Song", repository.card.value?.title)
    }

    @Test
    fun askingForTheCardForgetsADismissedPlayer() = runTest {
        val repository = repository(backgroundScope)
        repository.dismissPlaying(playing("music.app", "Song", key = "first"))
        gateway.controllers = emptyList()
        repository.refresh()

        repository.showCard()
        gateway.controllers = listOf(
            playing("music.app", "Song", key = "second").apply {
                playback = playbackState(PlaybackState.STATE_PAUSED)
            },
        )
        repository.refresh()

        assertEquals("Song", repository.card.value?.title)
    }

    @Test
    fun bufferingDoesNotBringADismissedCardBack() = runTest {
        val controller = playing("music.app", "Song")
        val repository = repository(backgroundScope)
        repository.dismissPlaying(controller)

        controller.emitPlayback(playbackState(PlaybackState.STATE_PAUSED))
        controller.emitPlayback(playbackState(PlaybackState.STATE_BUFFERING))

        assertNull(repository.card.value)
    }

    @Test
    fun detailsArrivingLaterForTheSameTrackKeepTheCardHidden() = runTest {
        val controller = playing("music.app", "Song").apply { media = mediaMetadata("Song", artist = null) }
        val repository = repository(backgroundScope)
        repository.dismissPlaying(controller)

        controller.emitMetadata(mediaMetadata("Song", artist = "Late artist"))
        assertNull(repository.card.value)

        controller.emitMetadata(mediaMetadata("Next Song", artist = "Late artist"))
        assertEquals("Next Song", repository.card.value?.title)
    }

    private fun AndroidMediaPlaybackRepository.dismissPlaying(controller: FakeSessionController) {
        gateway.controllers = listOf(controller)
        refresh()
        dismissCard()
        assertNull(card.value)
    }

    @Test
    fun dismissingAPlayerThatCannotPauseStopsIt() = runTest {
        val controller = playing("radio.app", "Stream").apply {
            playback = playbackState(PlaybackState.STATE_PLAYING, PlaybackState.ACTION_STOP)
        }
        gateway.controllers = listOf(controller)
        val repository = repository(backgroundScope)
        repository.refresh()

        repository.dismissCard()

        assertEquals(listOf("stop"), controller.transport.calls)
        assertNull(repository.card.value)
    }

    @Test
    fun openingTheCardShowsThePlayersOwnScreen() = runTest {
        val screen = playerScreen()
        val repository = showing(playing("music.app", "Song").apply { playerScreen = screen })

        repository.openSession(CARD)

        assertEquals(listOf(screen to CARD), openedScreens)
        assertTrue(apps.launched.isEmpty())
    }

    @Test
    fun aPlayerWithoutItsOwnScreenOpensAsAnApp() = runTest {
        listMusicApp()
        val repository = showing(playing("music.app", "Song"))

        repository.openSession(CARD)

        assertEquals(listOf(MUSIC_APP to CARD), apps.launched)
    }

    @Test
    fun aCancelledPlayerScreenFallsBackToTheApp() = runTest {
        listMusicApp()
        playerScreenOpens = false
        val repository = showing(playing("music.app", "Song").apply { playerScreen = playerScreen() })

        repository.openSession(CARD)

        assertEquals(1, openedScreens.size)
        assertEquals(listOf(MUSIC_APP to CARD), apps.launched)
    }

    private fun TestScope.showing(controller: FakeSessionController): AndroidMediaPlaybackRepository {
        gateway.controllers = listOf(controller)
        return repository(backgroundScope).also { it.refresh() }
    }

    private fun playerScreen(): PendingIntent =
        PendingIntent.getActivity(context, 0, Intent("player"), PendingIntent.FLAG_IMMUTABLE)

    private fun listMusicApp() {
        val entry = AppEntry(id = MUSIC_APP, label = "Music", profileKind = ProfileKind.Personal, section = "M")
        index.indexFlow.value = AppIndex.Loading.copy(
            status = AppIndexStatus.Ready,
            sections = listOf(AppSection("M", listOf(entry))),
        )
    }

    @Test
    fun losingAccessHidesTheCard() = runTest {
        val controller = playing("music.app", "Song")
        gateway.controllers = listOf(controller)
        val repository = repository(backgroundScope)
        repository.refresh()
        assertNotNull(repository.card.value)

        gateway.failWith = SecurityException()
        repository.refresh()

        assertNull(repository.card.value)
        assertTrue(controller.callbacks.isEmpty())
    }

    private fun playbackState(state: Int, actions: Long = ALL_ACTIONS) =
        PlaybackState.Builder()
            .setState(
                state,
                0L,
                1f,
                System.nanoTime() / 1_000_000,
            )
            .setActions(actions)
            .build()

    private fun mediaMetadata(title: String, artist: String? = "Artist") =
        MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, artist)
            .putLong(MediaMetadata.METADATA_KEY_DURATION, 60_000L)
            .build()

    private class FakeListenerProvider(
        var component: ComponentName?,
    ) : NotificationListenerProvider {
        override fun listenerComponent(): ComponentName? = component
    }

    private class FakeGateway : MediaSessionGateway {
        var controllers: List<SessionController> = emptyList()
        var failWith: SecurityException? = null
        var controllersCalls = 0
        var watchCalls = 0

        override fun controllers(listener: ComponentName): List<SessionController> {
            controllersCalls++
            failWith?.let { throw it }
            return controllers
        }

        override fun watch(listener: ComponentName, onChanged: () -> Unit): AutoCloseable {
            watchCalls++
            return AutoCloseable { }
        }
    }

    @Test
    fun `a playback change keeps the track without copying its metadata again`() = runTest {
        val player = playing("music", "Song")
        gateway.controllers = listOf(player)
        val repository = repository(backgroundScope)
        runCurrent()
        val reads = player.metadataReads

        player.emitPlayback(playbackState(PlaybackState.STATE_PAUSED))
        runCurrent()

        assertEquals(reads, player.metadataReads)
        assertEquals("Song", repository.card.value?.title)
    }

    @Test
    fun `artwork is kept at card size`() = runTest {
        val player = playing("music", "Song")
        player.media = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, "Song")
            .putBitmap(MediaMetadata.METADATA_KEY_ART, createBitmap(1200, 600))
            .build()
        gateway.controllers = listOf(player)
        val repository = repository(backgroundScope)
        runCurrent()

        val artwork = repository.card.value?.artwork
        assertEquals(320, artwork?.width)
        assertEquals(160, artwork?.height)
    }

    private class FakeSessionController(
        override val packageName: String,
        override val key: String,
    ) : SessionController {
        var playback: PlaybackState? = null
        var media: MediaMetadata? = null
        val transport = FakeTransport()
        val callbacks = mutableListOf<MediaController.Callback>()

        fun emitPlayback(state: PlaybackState) {
            playback = state
            callbacks.forEach { it.onPlaybackStateChanged(state) }
        }

        fun emitMetadata(value: MediaMetadata) {
            media = value
            callbacks.forEach { it.onMetadataChanged(value) }
        }

        override fun playbackState(): PlaybackState? = playback

        var metadataReads = 0

        override fun metadata(): MediaMetadata? {
            metadataReads++
            return media
        }

        override fun transportControls(): SessionTransport = transport

        var playerScreen: PendingIntent? = null

        override fun sessionActivity() = playerScreen

        override fun addCallback(callback: MediaController.Callback) {
            callbacks += callback
        }

        override fun removeCallback(callback: MediaController.Callback) {
            callbacks -= callback
        }
    }

    private class FakeTransport : SessionTransport {
        val calls = mutableListOf<String>()

        override fun play() {
            calls += "play"
        }

        override fun pause() {
            calls += "pause"
        }

        override fun skipToNext() {
            calls += "next"
        }

        override fun skipToPrevious() {
            calls += "previous"
        }

        override fun stop() {
            calls += "stop"
        }

        override fun seekTo(positionMs: Long) {
            calls += "seek $positionMs"
        }
    }

    private class FakeAppLauncher : AppLauncher {
        val launched = mutableListOf<Pair<AppEntryId, SourceBounds?>>()

        override fun launch(id: AppEntryId, sourceBounds: SourceBounds?): Boolean {
            launched += id to sourceBounds
            return true
        }

        override fun openAppInfo(id: AppEntryId, sourceBounds: SourceBounds?) = false

        override fun uninstall(id: AppEntryId) = false
    }

    private class FakeAppIndexRepository : AppIndexRepository {
        val indexFlow = MutableStateFlow(AppIndex.Loading)
        override val index: StateFlow<AppIndex> = indexFlow
        override val packageChanges: Flow<PackageChange> = emptyFlow()

        override fun refresh() = Unit

        override fun recheckPackage(packageName: String, profileSerial: Long) = Unit

        override fun markLaunched(id: AppEntryId) = Unit

        override suspend fun setProfilePaused(profileSerial: Long, paused: Boolean) = ProfilePauseResult.Failed
    }

    private companion object {
        val CARD = SourceBounds(10, 20, 300, 92)
        val MUSIC_APP = AppEntryId("music.app", "music.app.Main", 0L)
        const val ALL_ACTIONS =
            PlaybackState.ACTION_PLAY_PAUSE or
                PlaybackState.ACTION_PLAY or
                PlaybackState.ACTION_PAUSE or
                PlaybackState.ACTION_SKIP_TO_NEXT or
                PlaybackState.ACTION_SKIP_TO_PREVIOUS or
                PlaybackState.ACTION_STOP
    }
}
