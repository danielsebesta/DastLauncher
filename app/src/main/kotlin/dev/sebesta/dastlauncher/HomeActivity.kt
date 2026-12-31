package dev.sebesta.dastlauncher

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import dev.sebesta.dastlauncher.core.ui.firstframe.FirstFrameGate
import dev.sebesta.dastlauncher.core.ui.firstframe.FirstFrameGateOwner
import dev.sebesta.dastlauncher.core.ui.input.LauncherKeyHost
import dev.sebesta.dastlauncher.core.ui.input.LauncherKeyHostOwner
import dev.sebesta.dastlauncher.core.ui.input.launcherInputBridge
import dev.sebesta.dastlauncher.core.ui.launch.LaunchIconOwner
import dev.sebesta.dastlauncher.core.ui.launch.LaunchIcons
import dev.sebesta.dastlauncher.data.apps.LaunchOrigin
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryDigestIntents
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryOpenRequests
import dev.sebesta.dastlauncher.feature.search.SearchKey
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetActivityResults
import dev.sebesta.dastlauncher.home.BuildMarked
import dev.sebesta.dastlauncher.home.FirstRunGate
import dev.sebesta.dastlauncher.home.HomeRoute
import dev.sebesta.dastlauncher.home.LaunchTouchGuard
import dev.sebesta.dastlauncher.home.PlacedIconSource
import dev.sebesta.dastlauncher.home.applyHomeWindowPolicy
import dev.sebesta.dastlauncher.home.drawFirstFrameOnlyWhenFinished
import dev.sebesta.dastlauncher.home.keepBackWhileHomeApp
import dev.sebesta.dastlauncher.theme.AppTheme
import dev.sebesta.dastlauncher.theme.enableLauncherEdgeToEdge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class HomeActivity : ComponentActivity(), LauncherKeyHostOwner, FirstFrameGateOwner, LaunchIconOwner {
    @Inject
    internal lateinit var firstRunGate: dagger.Lazy<FirstRunGate>

    @Inject
    internal lateinit var homeRole: dagger.Lazy<HomeRoleRepository>

    @Inject
    internal lateinit var launchOrigin: LaunchOrigin

    @Inject
    lateinit var widgetResults: WidgetActivityResults

    @Inject
    internal lateinit var settings: SettingsRepository

    @Inject
    internal lateinit var summaryOpenRequests: SummaryOpenRequests

    internal var searchKeyListener: ((String) -> Unit)? = null

    internal var lastTouchedAt = 0L
        private set

    override val keyHost = LauncherKeyHost()

    override val firstFrameGate = FirstFrameGate()

    override val launchIcons = LaunchIcons()

    private val touchGuard = LaunchTouchGuard()

    private val inputBridge by lazy { launcherInputBridge(keyHost, closesAtRoot = false) }

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean = super.dispatchKeyEvent(inputBridge.translate(event))

    override fun dispatchTouchEvent(event: MotionEvent): Boolean =
        touchGuard.swallows(event.actionMasked) || super.dispatchTouchEvent(event)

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

    override fun onUserInteraction() {
        super.onUserInteraction()
        lastTouchedAt = SystemClock.uptimeMillis()
    }

    override fun onDestroy() {
        launchOrigin.detach(window.decorView)
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        keepBackWhileHomeApp(homeRole)
        enableLauncherEdgeToEdge(darkTheme = true)
        lifecycle.addObserver(touchGuard)
        launchOrigin.attach(window.decorView, PlacedIconSource(launchIcons, touchGuard))
        if (savedInstanceState == null) {
            openSetupWhenPending()
            summaryOpenRequests.requestWhenAsked(intent)
        }
        setContent {
            BuildMarked {
                AppTheme {
                    HomeRoute()
                }
            }
        }
        drawFirstFrameOnlyWhenFinished(firstFrameGate)
        lifecycleScope.launch {
            settings.home.collect { home -> applyHomeWindowPolicy(home) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            openSetupWhenPending()
        }
        summaryOpenRequests.requestWhenAsked(intent)
    }

    private fun openSetupWhenPending() {
        lifecycleScope.launch {
            if (withContext(Dispatchers.Default) { firstRunGate.get().setupIsPending() }) {
                startActivity(
                    Intent(this@HomeActivity, SettingsActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
                finish()
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        widgetResults.dispatch(requestCode, resultCode)
    }
}

private fun SummaryOpenRequests.requestWhenAsked(intent: Intent) {
    when (intent.action) {
        SummaryDigestIntents.ACTION_OPEN -> request()
        SummaryDigestIntents.ACTION_OPEN_QUIET -> request(quiet = true)
    }
}
