package dev.sebesta.dastlauncher

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.net.toUri
import dagger.hilt.android.AndroidEntryPoint
import dev.sebesta.dastlauncher.feature.settings.SettingsRoute
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.OnboardingRoute
import dev.sebesta.dastlauncher.icons.ProvideLauncherIcons
import dev.sebesta.dastlauncher.theme.AppTheme
import dev.sebesta.dastlauncher.theme.enableLauncherEdgeToEdge

/**
 * Onboarding and settings on their own opaque surface, in a task of their own so they stay in Recents and reopen where
 * they were left (settings spec rules 14 and 69). The system's Home press returns to home without any help from here.
 */
@AndroidEntryPoint
class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dark until Compose applies the resolved theme; AppTheme's SideEffect corrects light/dark icons.
        enableLauncherEdgeToEdge(darkTheme = true)
        setContent {
            AppTheme {
                // The favourites picker draws app icons, so the loader and shape are provided at this root: the
                // picker lives in feature/settings, which cannot reach the app's icon wiring.
                ProvideLauncherIcons {
                    OnboardingRoute(
                        onOpenHome = ::openHome,
                        settings = {
                            SettingsRoute(
                                onOpenHomeSettings = { startSafely(Intent(Settings.ACTION_HOME_SETTINGS)) },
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

    /** A phone without a browser has nowhere to show the page, and nothing else to do about it. */
    private fun openLink(url: String) {
        startSafely(Intent(Intent.ACTION_VIEW, url.toUri()))
    }

    /** A device with no handler for the intent must not crash the settings screen. */
    private fun startSafely(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Unit
        }
    }

    private fun openHome() {
        startActivity(Intent(this, HomeActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }
}
