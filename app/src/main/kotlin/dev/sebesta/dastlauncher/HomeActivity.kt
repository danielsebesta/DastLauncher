package dev.sebesta.dastlauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.onboarding.OnboardingRoute

/**
 * The one activity: home, and the screens of the first run. Which of them shows follows the home role and whether
 * onboarding is finished, not which intent opened it (onboarding spec rules 1, 5, 8 and 11).
 */
@AndroidEntryPoint
class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DastLauncherTheme {
                OnboardingRoute()
            }
        }
    }
}
