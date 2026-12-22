package dev.sebesta.dastlauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dagger.hilt.android.AndroidEntryPoint
import dev.sebesta.dastlauncher.feature.glance.steps.StepsPrivacyScreen
import dev.sebesta.dastlauncher.theme.AppTheme
import dev.sebesta.dastlauncher.theme.enableLauncherEdgeToEdge

@AndroidEntryPoint
class StepsPrivacyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableLauncherEdgeToEdge(darkTheme = true)
        setContent {
            AppTheme { StepsPrivacyScreen(onClose = ::finish) }
        }
    }
}
