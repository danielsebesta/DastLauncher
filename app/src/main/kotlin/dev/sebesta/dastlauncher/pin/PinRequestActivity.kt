package dev.sebesta.dastlauncher.pin

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostIds
import dev.sebesta.dastlauncher.theme.AppTheme
import dev.sebesta.dastlauncher.theme.enableLauncherEdgeToEdge

/**
 * Answers another app's request to pin a shortcut (app-popup rules 41 to 48) or a widget (widgets rules 19 to 21): a
 * translucent surface over the requesting app, so the user never leaves it and home never comes to the front. Any
 * intent without a usable request closes it at once.
 */
@AndroidEntryPoint
class PinRequestActivity : ComponentActivity() {
    private val viewModel: PinRequestViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dark until Compose applies the resolved theme; AppTheme's SideEffect corrects light/dark icons.
        enableLauncherEdgeToEdge(darkTheme = true)
        setContent {
            AppTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                when {
                    state.isDone -> LaunchedEffect(Unit) { finish() }
                    state.sheet != null -> PinRequestSheet(state = state, onEvent = viewModel::onEvent)
                }
                val configureAppWidgetId = state.configureAppWidgetId
                if (configureAppWidgetId != null) {
                    LaunchedEffect(configureAppWidgetId) { viewModel.startConfigure(this@PinRequestActivity) }
                }
            }
        }
        if (savedInstanceState == null) viewModel.open(intent)
    }

    /** A newer request replaces the confirmation on screen, which the session treats as cancelled (rule 46). */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.open(intent)
    }

    // The widget host starts the provider's configure screen, so its answer can only come back here.
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == WidgetHostIds.REQUEST_CONFIGURE) {
            viewModel.onConfigureResult(configured = resultCode == RESULT_OK)
        }
    }
}
