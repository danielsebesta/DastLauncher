package dev.sebesta.dastlauncher.feature.widgets.bind

import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostIds.REQUEST_BIND
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostIds.REQUEST_CONFIGURE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class WidgetActivityResult(val requestCode: Int, val resultCode: Int)

/**
 * Carries the result of the bind screen and the provider's configure screen from the activity to the widget
 * screens. The host starts the configure screen, so its answer comes back to `onActivityResult` and not to a result
 * launcher. The latest result is held until it is taken: after the process died during the configure screen, the
 * answer arrives before anything listens for it.
 */
@Singleton
class WidgetActivityResults @Inject constructor() {
    private val latest = MutableStateFlow<WidgetActivityResult?>(null)

    internal val pending: StateFlow<WidgetActivityResult?> = latest.asStateFlow()

    /** Call from `Activity.onActivityResult`. Codes that are not the widget codes are ignored. */
    fun dispatch(requestCode: Int, resultCode: Int) {
        if (requestCode == REQUEST_BIND || requestCode == REQUEST_CONFIGURE) {
            latest.value = WidgetActivityResult(requestCode, resultCode)
        }
    }

    internal fun take(result: WidgetActivityResult) {
        latest.compareAndSet(result, null)
    }
}
