package dev.sebesta.dastlauncher

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import dev.sebesta.dastlauncher.core.ui.firstframe.FirstFrameGate
import dev.sebesta.dastlauncher.core.ui.firstframe.FirstFrameGateOwner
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
import dev.sebesta.dastlauncher.home.drawFirstFrameOnlyWhenFinished
import dev.sebesta.dastlauncher.theme.AppTheme
import dev.sebesta.dastlauncher.theme.enableLauncherEdgeToEdge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class HomeActivity : ComponentActivity(), LauncherKeyHostOwner, FirstFrameGateOwner {
    @Inject
    internal lateinit var firstRunGate: dagger.Lazy<FirstRunGate>

    @Inject
    internal lateinit var launchOrigin: LaunchOrigin

    @Inject
    lateinit var widgetResults: WidgetActivityResults

    @Inject
    internal lateinit var settings: SettingsRepository

    @Inject
    internal lateinit var summaryOpenRequests: SummaryOpenRequests

    internal var searchKeyListener: ((String) -> Unit)? = null

    override val keyHost = LauncherKeyHost()

    override val firstFrameGate = FirstFrameGate()

    private val inputBridge by lazy { launcherInputBridge(keyHost, closesAtRoot = false) }

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean = super.dispatchKeyEvent(inputBridge.translate(event))

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean =
        inputBridge.onGenericMotion(event) || super.dispatchGenericMotionEvent(event)

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean =
        inputBridge.onKeyUp(event) || super.onKeyUp(keyCode, event)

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
        onBackPressedDispatcher.addCallback(this) {}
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
        drawFirstFrameOnlyWhenFinished(firstFrameGate)
        lifecycleScope.launch {
            settings.home.collect { home -> applyHomeWindowPolicy(home) }
        }
    }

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

    private fun openSummaryWhenAsked(intent: Intent) {
        if (intent.action == SummaryDigestIntents.ACTION_OPEN) summaryOpenRequests.request()
    }

    private fun showReadyScreenOnFirstStartAsHome() {
        lifecycleScope.launch {
            if (withContext(Dispatchers.Default) { firstRunGate.get().readyIsPending() }) {
                startActivity(
                    Intent(this@HomeActivity, SettingsActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        widgetResults.dispatch(requestCode, resultCode)
    }
}
