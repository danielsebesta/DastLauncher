package dev.sebesta.dastlauncher.feature.widgets.bind

import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostIds.REQUEST_BIND
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostIds.REQUEST_CONFIGURE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class WidgetActivityResult(val requestCode: Int, val resultCode: Int)

@Singleton
class WidgetActivityResults @Inject constructor() {
    private val latest = MutableStateFlow<WidgetActivityResult?>(null)

    internal val pending: StateFlow<WidgetActivityResult?> = latest.asStateFlow()

    fun dispatch(requestCode: Int, resultCode: Int) {
        if (requestCode == REQUEST_BIND || requestCode == REQUEST_CONFIGURE) {
            latest.value = WidgetActivityResult(requestCode, resultCode)
        }
    }

    internal fun take(result: WidgetActivityResult) {
        latest.compareAndSet(result, null)
    }
}
