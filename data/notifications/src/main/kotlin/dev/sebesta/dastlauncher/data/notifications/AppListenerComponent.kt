package dev.sebesta.dastlauncher.data.notifications

import android.content.ComponentName
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AppListenerComponent @Inject constructor(
    @ApplicationContext private val context: Context,
) : ListenerComponentProvider {
    override val component: ComponentName = NotificationAccessPages.component(context)
}
