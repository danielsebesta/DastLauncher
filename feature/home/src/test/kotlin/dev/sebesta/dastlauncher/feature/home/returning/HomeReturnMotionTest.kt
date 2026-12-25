package dev.sebesta.dastlauncher.feature.home.returning

import android.content.ComponentName
import android.content.Intent
import android.graphics.RectF
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import android.view.SurfaceControl
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.ui.launch.IconPlace
import dev.sebesta.dastlauncher.core.ui.launch.LandingSpot
import dev.sebesta.dastlauncher.core.ui.launch.LaunchEcho
import dev.sebesta.dastlauncher.core.ui.launch.LaunchIconOwner
import dev.sebesta.dastlauncher.core.ui.launch.LaunchIcons
import dev.sebesta.dastlauncher.core.ui.launch.launchIcon
import dev.sebesta.dastlauncher.data.library.ProfileKind
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
class HomeReturnMotionTest {
    class IconActivity : ComponentActivity(), LaunchIconOwner {
        override val launchIcons = LaunchIcons()
    }

    @get:Rule
    val compose = createEmptyComposeRule()

    private val activity by lazy { Robolectric.buildActivity(IconActivity::class.java).setup().get() }

    private val maps = AppEntryId("com.maps", "com.maps.Main", 0L)
    private val answers = mutableListOf<Message>()
    private val system = Messenger(
        Handler(Looper.getMainLooper()) { message ->
            answers += Message.obtain(message)
            true
        },
    )

    private val icons get() = activity.launchIcons
    private val motion by lazy { HomeReturnMotion(icons, home, carrier, time) { 0L } }
    private val control = SurfaceControl.Builder().setName("icon").build()
    private val carrier = object : IconCarrier {
        override suspend fun carry(spot: LandingSpot, whileDrawn: suspend (SurfaceControl) -> Unit) =
            if (carrierFails) error("no surface") else delay(carrierMillis).also { whileDrawn(control) }
    }
    private val time = TestTimeSource()
    private var carrierMillis = 0L
    private var carrierFails = false
    private lateinit var scope: CoroutineScope
    private val home = object : LandingHome {
        override var isAtRest = true

        override var layer = ReturnLayer.Home

        override fun rest() {
            isAtRest = true
            iconTop = 300
        }
    }
    private var iconTop by mutableIntStateOf(300)
    private var iconPlace by mutableStateOf(IconPlace.Home)
    private var iconShown by mutableStateOf(true)
    private var favouriteShown by mutableStateOf(false)
    private var shortcut: ShortcutKey? by mutableStateOf(null)
    private val spec = tween<Float>(durationMillis = 200)

    private fun show() {
        activity.setContent {
            scope = rememberCoroutineScope()
            Box(Modifier.fillMaxSize()) {
                if (iconShown) Box(Modifier.offset(20.dp, iconTop.dp).launchIcon(maps, iconPlace).size(48.dp))
                if (favouriteShown) Box(Modifier.offset(20.dp, 60.dp).launchIcon(maps, IconPlace.Home).size(48.dp))
                shortcut?.let {
                    Box(Modifier.offset(20.dp, 400.dp).launchIcon(it.stableId, IconPlace.Home).size(48.dp))
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
    }

    private fun contract(packageName: String = "com.maps") = GestureNavContract.takeFrom(
        Intent().putExtra(
            GestureNavContract.EXTRA_CONTRACT,
            Bundle().apply {
                putParcelable(Intent.EXTRA_COMPONENT_NAME, ComponentName(packageName, "$packageName.Main"))
                putParcelable(Intent.EXTRA_USER, Process.myUserHandle())
                putParcelable(
                    GestureNavContract.EXTRA_REMOTE_CALLBACK,
                    Message.obtain().apply { replyTo = system },
                )
            },
        ),
    )

    private fun stop(screenOff: Boolean = false) {
        compose.runOnUiThread { scope.launch { motion.onStopped(screenOff) } }
        advance(32)
    }

    private fun resume(contract: GestureNavContract? = null): Job = compose.runOnUiThread<Job> {
        scope.launch { if (contract == null) motion.onResumed(spec) else motion.onContract(contract, spec) }
    }

    private fun advance(millis: Long) {
        compose.mainClock.advanceTimeBy(millis)
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Suppress("DEPRECATION")
    private fun Message.iconPosition(): RectF? = data.getParcelable(GestureNavContract.EXTRA_ICON_POSITION)

    @Suppress("DEPRECATION")
    private fun Message.iconSurface(): SurfaceControl? = data.getParcelable(GestureNavContract.EXTRA_ICON_SURFACE)

    @Suppress("DEPRECATION")
    private fun Message.finish() =
        checkNotNull(data.getParcelable<Message>(GestureNavContract.EXTRA_FINISH_CALLBACK))

    @Test
    fun `home settles after an app that was launched and touches nothing before it returns`() {
        show()
        compose.runOnUiThread { icons.onLaunched(maps) }
        stop()
        assertEquals(1f, motion.arrival.value, 0f)

        resume()
        advance(64)
        assertTrue(motion.arrival.value < 1f)

        advance(400)
        assertEquals(1f, motion.arrival.value, 0f)
    }

    @Test
    fun `home stays still after settings or an unlock`() {
        show()
        stop()
        resume()
        advance(64)
        assertEquals(1f, motion.arrival.value, 0f)

        compose.runOnUiThread { icons.onLaunched(maps) }
        stop(screenOff = true)
        resume()
        advance(64)
        assertEquals(1f, motion.arrival.value, 0f)
    }

    @Test
    fun `reduced motion and a zero duration scale keep home still`() {
        show()
        motion.reducedMotion = true
        compose.runOnUiThread { icons.onLaunched(maps) }
        stop()
        resume()
        advance(64)
        assertEquals(1f, motion.arrival.value, 0f)

        motion.reducedMotion = false
        compose.runOnUiThread { icons.onLaunched(maps) }
        stop()
        val still = object : MotionDurationScale {
            override val scaleFactor = 0f
        }
        compose.runOnUiThread { scope.launch(still) { motion.onResumed(spec) } }
        advance(64)
        assertEquals(1f, motion.arrival.value, 0f)
    }

    @Test
    fun `the contract is answered with the icon alone and the icon bounces when the window has landed`() {
        show()
        stop()
        resume(contract())
        advance(64)

        assertEquals(RectF(40f, 600f, 136f, 696f), answers.first().iconPosition())
        assertEquals(1f, motion.arrival.value, 0f)
        assertNull(icons.echo.request)

        val finish = answers.last().finish()
        finish.replyTo.send(finish)
        advance(64)
        assertNotNull(icons.echo.request)
    }

    @Test
    fun `slower system animations give the window more time to land`() {
        show()
        stop()
        val slow = object : MotionDurationScale {
            override val scaleFactor = 10f
        }
        compose.runOnUiThread { scope.launch(slow) { motion.onContract(checkNotNull(contract()), spec) } }
        advance(2_000)
        assertTrue(iconIsHidden())

        advance(9_000)
        assertFalse(iconIsHidden())
    }

    private fun iconIsHidden() = checkNotNull(icons.landingSpot { it == maps }).isCovered

    @Test
    fun `the icon is hidden only while the system carries it`() {
        show()
        stop()
        resume(contract())
        advance(64)
        assertTrue(iconIsHidden())
        assertSame(control, answers.last().iconSurface())

        val finish = answers.last().finish()
        finish.replyTo.send(finish)
        advance(64)
        assertFalse(iconIsHidden())
    }

    @Test
    fun `the icon comes back when the end is never reported or home is left again`() {
        show()
        stop()
        resume(contract())
        advance(1_100)
        assertFalse(iconIsHidden())

        stop()
        val landing = resume(contract())
        advance(64)
        assertTrue(iconIsHidden())
        compose.runOnUiThread { landing.cancel() }
        advance(32)
        assertFalse(iconIsHidden())
    }

    @Test
    fun `a picture that is ready too late leaves the icon in its row`() {
        carrierMillis = 400
        show()
        stop()
        resume(contract())
        repeat(8) {
            time += 50.milliseconds
            advance(100)
            assertFalse(iconIsHidden())
        }
        assertEquals(1, answers.size)
    }

    @Test
    fun `a surface that cannot be made leaves the landing and the icon alone`() {
        carrierFails = true
        show()
        stop()
        resume(contract())
        advance(64)
        assertFalse(iconIsHidden())

        val finish = answers.single().finish()
        finish.replyTo.send(finish)
        advance(64)
        assertNotNull(icons.echo.request)
    }

    @Test
    fun `reduced motion never hides the icon`() {
        show()
        motion.reducedMotion = true
        stop()
        resume(contract())
        advance(64)

        assertEquals(1, answers.size)
        assertFalse(iconIsHidden())
    }

    private fun landingAfterShortcutOf(profile: ProfileKind): Float? {
        val key = ShortcutKey("com.maps", "home", profile)
        shortcut = key
        show()
        compose.runOnUiThread { icons.onLaunched(key.stableId) }
        stop()
        resume(contract())
        advance(64)
        return answers.first().iconPosition()?.top
    }

    @Test
    fun `an app opened by its shortcut lands in the shortcut`() {
        assertEquals(800f, landingAfterShortcutOf(ProfileKind.Personal))
    }

    @Test
    fun `a work shortcut does not take the personal app`() {
        assertEquals(600f, landingAfterShortcutOf(ProfileKind.Work))
    }

    @Test
    fun `a landing whose end is never reported still ends`() {
        show()
        stop()
        resume(contract())
        advance(64)
        assertNull(icons.echo.request)

        advance(1_100)

        assertNotNull(icons.echo.request)
    }

    @Test
    fun `home reaches its full size although resuming interrupts the settling after a contract`() {
        show()
        compose.runOnUiThread { icons.onLaunched("elsewhere") }
        stop()
        val afterContract = resume(contract(packageName = "com.other"))
        advance(32)
        assertTrue(motion.arrival.value < 1f)

        compose.runOnUiThread { afterContract.cancel() }
        resume()
        advance(400)

        assertEquals(1f, motion.arrival.value, 0f)
    }

    @Test
    fun `home that is resumed twice in a row still reaches its full size`() {
        show()
        compose.runOnUiThread { icons.onLaunched(maps) }
        stop()
        val first = resume()
        advance(64)
        assertTrue(motion.arrival.value < 1f)

        compose.runOnUiThread { first.cancel() }
        resume()
        advance(400)

        assertEquals(1f, motion.arrival.value, 0f)
    }

    @Test
    fun `an app without a visible icon gets no answer and home settles by itself`() {
        show()
        compose.runOnUiThread { icons.onLaunched("elsewhere") }
        stop()
        resume(contract(packageName = "com.other"))
        advance(160)
        assertTrue(answers.isEmpty())
        assertTrue(motion.arrival.value < 1f)

        advance(400)
        iconShown = false
        advance(32)
        stop()
        resume(contract())
        advance(400)
        assertTrue(answers.isEmpty())
    }

    private fun change(block: () -> Unit) {
        compose.runOnUiThread {
            block()
            Snapshot.sendApplyNotifications()
        }
        advance(64)
    }

    private fun returnAfterLaunch() {
        compose.runOnUiThread { icons.onLaunched(maps) }
        stop()
        compose.runOnUiThread { scope.launch { icons.echo.rest() } }
        launchEcho = icons.echo.request
        resume(contract())
        advance(400)
    }

    private var launchEcho: LaunchEcho.Request? = null

    private fun assertNothingLanded() {
        assertTrue(answers.isEmpty())
        assertSame("no icon bounces", launchEcho, icons.echo.request)
        assertFalse(motion.isLanding)
    }

    @Test
    fun `an icon outside Home is no place to land and does not bounce`() {
        show()
        listOf(IconPlace.AppList, IconPlace.Search, IconPlace.Folder).forEach { place ->
            change { iconPlace = place }
            returnAfterLaunch()
            assertNothingLanded()
        }
    }

    @Test
    fun `a kept list or folder stays and takes the window back into its own icon`() {
        show()
        home.isAtRest = false
        val kept = listOf(ReturnLayer.AppList to 100, ReturnLayer.Folder to 220, ReturnLayer.ScrolledHome to 160)
        kept.forEach { (layer, top) ->
            val place = layer.place
            home.layer = layer
            answers.clear()
            change {
                iconPlace = place
                iconTop = top
            }
            returnAfterLaunch()
            val spot = checkNotNull(icons.landingSpot(setOf(place)) { it == maps })
            assertEquals(spot.bounds.top, checkNotNull(answers.first().iconPosition()).top)
            assertFalse(home.isAtRest)
        }
    }

    @Test
    fun `an open list that closes on the way home never gives away the place of its icon`() {
        show()
        change { iconPlace = IconPlace.AppList }
        home.isAtRest = false

        returnAfterLaunch()

        assertTrue(home.isAtRest)
        assertNothingLanded()
    }

    @Test
    fun `a kept list without the icon of the closing app takes nothing in`() {
        show()
        change { iconPlace = IconPlace.AppList }
        home.isAtRest = false
        home.layer = ReturnLayer.AppList
        compose.runOnUiThread { icons.onLaunched(maps) }
        stop()

        resume(contract(packageName = "com.camera"))
        advance(400)

        assertTrue(answers.isEmpty())
        assertFalse(home.isAtRest)
    }

    @Test
    fun `an app that home opened in another way still lands in its own row`() {
        show()
        change { iconPlace = IconPlace.AppList }
        home.isAtRest = false
        home.layer = ReturnLayer.AppList
        stop()

        resume(contract())
        advance(64)

        assertEquals(600f, checkNotNull(answers.first().iconPosition()).top)
    }

    @Test
    fun `a favourite scrolled out of the window or cut by its edge is no place to land`() {
        show()
        listOf(-60, -4, 700, 900).forEach { top ->
            change { iconTop = top }
            returnAfterLaunch()
            assertNothingLanded()
        }
    }

    @Test
    fun `a home that has to come to rest first is no place to land`() {
        show()
        change { iconTop = 100 }
        home.isAtRest = false

        returnAfterLaunch()

        assertTrue(home.isAtRest)
        assertNothingLanded()
    }

    @Test
    fun `a favourite opened from the kept list lands in the list although home has it too`() {
        show()
        change { iconPlace = IconPlace.AppList }
        home.isAtRest = false
        home.layer = ReturnLayer.AppList
        change { favouriteShown = true }

        returnAfterLaunch()

        assertEquals(setOf(600f), answers.map { checkNotNull(it.iconPosition()).top }.toSet())
    }

    @Test
    fun `of two rows of one app the window lands in the one that was tapped`() {
        show()
        change { favouriteShown = true }
        home.isAtRest = false
        home.layer = ReturnLayer.AppList
        compose.runOnUiThread {
            icons.boundsOf(maps, near = Rect(0f, 100f, 720f, 240f))
            icons.onLaunched(maps)
        }
        stop()

        resume(contract())
        advance(64)

        assertEquals(120f, checkNotNull(answers.first().iconPosition()).top)
    }

    @Test
    fun `a lookup for a launch that failed leaves no wrong icon behind`() {
        show()
        change { shortcut = ShortcutKey("com.maps", "home", ProfileKind.Personal) }
        home.isAtRest = false
        home.layer = ReturnLayer.ScrolledHome
        compose.runOnUiThread {
            icons.boundsOf(shortcut?.stableId)
            icons.onLaunched(maps)
        }
        stop()

        resume(contract())
        advance(64)

        assertEquals(600f, checkNotNull(answers.first().iconPosition()).top)
    }

    @Test
    fun `an icon that leaves the screen while the window lands is followed by no other icon`() {
        show()
        change { iconPlace = IconPlace.AppList }
        home.layer = ReturnLayer.AppList
        compose.runOnUiThread { icons.onLaunched(maps) }
        stop()
        resume(contract())
        advance(32)
        val sent = answers.size

        change { iconTop = 900 }

        assertEquals(sent, answers.size)
    }

    @Test
    fun `home without a contract is at rest before its first frame`() {
        show()
        home.isAtRest = false
        stop()

        compose.runOnUiThread { scope.launch(start = CoroutineStart.UNDISPATCHED) { motion.onResumed(spec) } }

        assertTrue(home.isAtRest)
    }

    @Test
    fun `a kept list is left alone without a contract`() {
        show()
        home.isAtRest = false
        home.layer = ReturnLayer.AppList
        stop()

        resume()
        advance(64)

        assertFalse(home.isAtRest)
    }

    @Test
    fun `an icon that is gone or has moved leaves no old place behind`() {
        show()
        change { iconTop = 200 }
        assertEquals(400f, checkNotNull(icons.landingSpot { it == maps }).bounds.top)

        change { iconShown = false }
        assertNull(icons.landingSpot { true })
        assertNull(icons.boundsOf(maps))
    }
}
