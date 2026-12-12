package dev.sebesta.dastlauncher.data.notifications

import android.content.Context
import android.service.notification.NotificationListenerService
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class EnabledListenerAccess @Inject constructor(
    @ApplicationContext private val context: Context,
    private val listener: ListenerComponentProvider,
) : NotificationAccess {
    private val enabled = MutableStateFlow(isEnabled())

    override val granted: Flow<Boolean> = enabled.asStateFlow()

    override fun refresh() {
        enabled.value = isEnabled()
    }

    override fun rebind() {
        NotificationListenerService.requestRebind(listener.component)
    }

    private fun isEnabled(): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
}
