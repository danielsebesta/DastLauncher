package dev.sebesta.dastlauncher

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import dev.sebesta.dastlauncher.core.ui.input.LauncherKeyHost
import dev.sebesta.dastlauncher.core.ui.input.LauncherKeyHostOwner
import dev.sebesta.dastlauncher.core.ui.input.launcherInputBridge
import dev.sebesta.dastlauncher.data.apps.LaunchOrigin
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryDigestIntents
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryOpenRequests
import dev.sebesta.dastlauncher.feature.search.SearchKey
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetActivityResults
import dev.sebesta.dastlauncher.home.FirstRunGate
import dev.sebesta.dastlauncher.home.HomeRoute
import dev.sebesta.dastlauncher.theme.AppTheme
import dev.sebesta.dastlauncher.theme.enableLauncherEdgeToEdge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Home and nothing else. The system's home intent starts it; DastLauncher's own icon opens [SettingsActivity], which
 * carries onboarding and settings in a task of their own (settings spec rule 69).
 */
@AndroidEntryPoint
class HomeActivity : ComponentActivity(), LauncherKeyHostOwner {
    // Lazy, and only asked off the main thread: it calls the role manager, which the first frame must not wait for.
    @Inject
    internal lateinit var firstRunGate: dagger.Lazy<FirstRunGate>

    /** Launches from home reveal from the tapped row; see [LaunchOrigin]. */
    @Inject
    internal lateinit var launchOrigin: LaunchOrigin

    @Inject
    lateinit var widgetResults: WidgetActivityResults

    @Inject
    internal lateinit var settings: SettingsRepository

    @Inject
    internal lateinit var summaryOpenRequests: SummaryOpenRequests

    /**
     * What a hardware key that opens search from home does; the home surface registers it while it is on screen, so
     * keys pressed while home is not showing do nothing (search rule 1). Null means no surface wants one.
     */
    internal var searchKeyListener: ((String) -> Unit)? = null

    override val keyHost = LauncherKeyHost()

    private val inputBridge by lazy { launcherInputBridge(keyHost, closesAtRoot = false) }

    /**
     * Gamepad A is the D-pad's centre key, so every key is translated before the view hierarchy sees it. Lint's
     * group restriction on the super call is about androidx's own libraries: here it is the only way into the
     * hierarchy's usual dispatch, which this override must keep.
     */
    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean = super.dispatchKeyEvent(inputBridge.translate(event))

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean =
        inputBridge.onGenericMotion(event) || super.dispatchGenericMotionEvent(event)

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean =
        inputBridge.onKeyUp(event) || super.onKeyUp(keyCode, event)

    /**
     * A launcher key no focused element took goes to the surface that is showing (accessibility-input rule 3). Search
     * rule 1 then lets a printable key open search with its character, and the Search key or Ctrl+F open it empty.
     */
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (inputBridge.onKeyDown(event)) return true
        val listener = searchKeyListener
        val text = if (listener == null) null else SearchKey.initialTextFor(event)
        if (listener == null || text == null) return super.onKeyDown(keyCode, event)
        listener(text)
        return true
    }

    override fun onDestroy() {
        launchOrigin.detach(window.decorView)
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dark until Compose applies the resolved theme; AppTheme's SideEffect corrects light/dark icons.
        enableLauncherEdgeToEdge(darkTheme = true)
        launchOrigin.attach(window.decorView)
        if (savedInstanceState == null) {
            showReadyScreenOnFirstStartAsHome()
            openSummaryWhenAsked(intent)
        }
        setContent {
            AppTheme {
                HomeRoute()
            }
        }
        lifecycleScope.launch {
            settings.home.collect { home -> applyHomeWindowPolicy(home) }
        }
    }

    /** The two home-only window rules: rotation (parity T6) and the hideable status bar (parity C10). */
    private fun applyHomeWindowPolicy(home: HomeSettings) {
        requestedOrientation = when (home.rotation) {
            HomeRotation.FollowSystem -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            HomeRotation.PortraitOnly -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (home.hideStatusBar) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.statusBars())
        } else {
            controller.show(WindowInsetsCompat.Type.statusBars())
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            lifecycleScope.launch { withContext(Dispatchers.Default) { firstRunGate.get().homePressed() } }
        }
        openSummaryWhenAsked(intent)
    }

    /** The scheduled summary's notification opens home with the summary sheet showing. */
    private fun openSummaryWhenAsked(intent: Intent) {
        if (intent.action == SummaryDigestIntents.ACTION_OPEN) summaryOpenRequests.request()
    }

    /** Onboarding spec rule 8: becoming the home app by any path shows the Ready screen once. */
    private fun showReadyScreenOnFirstStartAsHome() {
        lifecycleScope.launch {
            if (withContext(Dispatchers.Default) { firstRunGate.get().readyIsPending() }) {
                startActivity(
                    Intent(this@HomeActivity, SettingsActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }
    }

    // The widget host starts the provider's configure screen, so its answer can only come back here.
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        widgetResults.dispatch(requestCode, resultCode)
    }
}
