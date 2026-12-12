package dev.sebesta.dastlauncher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dagger.hilt.android.AndroidEntryPoint
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.home.HomeRoute
import dev.sebesta.dastlauncher.setup.SetupRoute

@AndroidEntryPoint
class HomeActivity : ComponentActivity() {
    private var showsSetup by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        showsSetup = intent.isFromLauncherIcon()
        setContent {
            DastLauncherTheme {
                if (showsSetup) SetupRoute() else HomeRoute()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // A recreated activity reads its intent again, so a rotation keeps the screen that is open now.
        setIntent(intent)
        showsSetup = intent.isFromLauncherIcon()
    }
}

/** Launchers open app-list entries with [Intent.CATEGORY_LAUNCHER]; the Home button sends [Intent.CATEGORY_HOME]. */
private fun Intent.isFromLauncherIcon(): Boolean = hasCategory(Intent.CATEGORY_LAUNCHER)
