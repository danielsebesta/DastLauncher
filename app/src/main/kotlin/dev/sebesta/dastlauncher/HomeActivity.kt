package dev.sebesta.dastlauncher

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.feature.search.SearchKey
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetActivityResults
import dev.sebesta.dastlauncher.onboarding.OnboardingRoute
import javax.inject.Inject

/**
 * The one activity: home, and the screens of the first run. Which of them shows follows the home role and whether
 * onboarding is finished, not which intent opened it (onboarding spec rules 1, 5, 8 and 11).
 */
@AndroidEntryPoint
class HomeActivity : ComponentActivity() {
    @Inject
    lateinit var settings: LauncherSettingsStore

    @Inject
    lateinit var widgetResults: WidgetActivityResults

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
            val themeMode by settings.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.System)
            val useSystemFont by settings.useSystemFont.collectAsStateWithLifecycle(initialValue = false)
            DastLauncherTheme(themeMode = themeMode, useSystemFont = useSystemFont) {
                OnboardingRoute()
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
