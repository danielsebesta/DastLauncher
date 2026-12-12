package dev.sebesta.dastlauncher

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.search.SearchKey
import dev.sebesta.dastlauncher.onboarding.OnboardingRoute

/**
 * The one activity: home, and the screens of the first run. Which of them shows follows the home role and whether
 * onboarding is finished, not which intent opened it (onboarding spec rules 1, 5, 8 and 11).
 */
@AndroidEntryPoint
class HomeActivity : ComponentActivity() {
    /**
     * What a hardware key that opens search from home does; the home surface registers it while it is on screen, so
     * keys pressed on the first-run screens do nothing (search rule 1). Null means no surface wants one.
     */
    internal var searchKeyListener: ((String) -> Unit)? = null

    /** Search rule 1: a printable key opens search with its character, and the Search key or Ctrl+F opens it empty. */
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val listener = searchKeyListener
        val text = if (listener == null) null else SearchKey.initialTextFor(event)
        if (listener == null || text == null) return super.onKeyDown(keyCode, event)
        listener(text)
        return true
    }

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
