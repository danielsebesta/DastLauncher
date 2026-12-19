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

@AndroidEntryPoint
class PinRequestActivity : ComponentActivity() {
    private val viewModel: PinRequestViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.open(intent)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == WidgetHostIds.REQUEST_CONFIGURE) {
            viewModel.onConfigureResult(configured = resultCode == RESULT_OK)
        }
    }
}
