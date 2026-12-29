package dev.sebesta.dastlauncher.data.notifications

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationSettings
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface NotificationsModule {
    @Binds
    fun notificationRules(store: StoredNotificationRules): NotificationRules

    @Binds
    fun notificationAccess(access: EnabledListenerAccess): NotificationAccess

    @Binds
    fun rowNotificationsSource(source: InMemoryRowNotificationsSource): RowNotificationsSource

    @Binds
    fun companionBatteries(batteries: InMemoryCompanionBatteries): CompanionBatteries

    @Binds
    fun notificationPictures(pictures: ListenerNotificationPictures): NotificationPictures

    @Binds
    fun listenerComponentProvider(provider: AppListenerComponent): ListenerComponentProvider

    @Binds
    fun installSource(source: PackageManagerInstallSource): InstallSource

    companion object {
        @Provides
        @Singleton
        @NotificationsScope
        fun notificationsScope(@IoDispatcher dispatcher: CoroutineDispatcher): CoroutineScope =
            CoroutineScope(SupervisorJob() + dispatcher)
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal object NotificationsProvides {
    @Provides
    @Singleton
    fun notificationStore(@ApplicationContext context: Context): NotificationStore =
        NotificationStore(ownPackageName = context.packageName, settings = NotificationSettings())
}
