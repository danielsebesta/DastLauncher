package dev.sebesta.dastlauncher

import android.annotation.SuppressLint
import android.app.ActivityOptions
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.net.toUri
import dagger.hilt.android.AndroidEntryPoint
import dev.sebesta.dastlauncher.core.ui.input.LauncherKeyHost
import dev.sebesta.dastlauncher.core.ui.input.LauncherKeyHostOwner
import dev.sebesta.dastlauncher.core.ui.input.launcherInputBridge
import dev.sebesta.dastlauncher.feature.home.demo.HomeDemo
import dev.sebesta.dastlauncher.feature.settings.SettingsRoute
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.OnboardingRoute
import dev.sebesta.dastlauncher.icons.ProvideLauncherIcons
import dev.sebesta.dastlauncher.theme.AppTheme
import dev.sebesta.dastlauncher.theme.enableLauncherEdgeToEdge

@AndroidEntryPoint
class SettingsActivity : ComponentActivity(), LauncherKeyHostOwner {
    override val keyHost = LauncherKeyHost()

    private val inputBridge by lazy { launcherInputBridge(keyHost, closesAtRoot = true) }

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean = super.dispatchKeyEvent(inputBridge.translate(event))

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean =
        inputBridge.onGenericMotion(event) || super.dispatchGenericMotionEvent(event)

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean =
        inputBridge.onKeyUp(event) || super.onKeyUp(keyCode, event)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableLauncherEdgeToEdge(darkTheme = true)
        setContent {
            AppTheme {
                ProvideLauncherIcons {
                    OnboardingRoute(
                        onOpenHome = {
                            openHome()
                            finish()
                        },
                        homeDemo = { description, demo -> HomeDemo(description, demo) },
                        settings = { openGuide ->
                            SettingsRoute(
                                onOpenGuide = openGuide,
                                onRestart = { LauncherRestart(this).restart() },
                                onOpenHomeSettings = { startSafely(Intent(Settings.ACTION_HOME_SETTINGS)) },
                                onTryHome = ::openHome,
                                onOpenAppInfo = {
                                    startSafely(
                                        Intent(
                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            "package:$packageName".toUri(),
                                        ),
                                    )
                                },
                                onOpenLink = { link -> openLink(link.url) },
                                onOpenAccessibilitySettings = {
                                    startSafely(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                                },
                            )
                        },
                    )
                }
            }
        }
    }

    private fun openLink(url: String) {
        startSafely(Intent(Intent.ACTION_VIEW, url.toUri()))
    }

    private fun startSafely(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Unit
        }
    }

    private fun openHome() {
        val fade = ActivityOptions.makeCustomAnimation(this, android.R.anim.fade_in, android.R.anim.fade_out)
        startActivity(
            Intent(this, HomeActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            fade.toBundle(),
        )
    }
}
