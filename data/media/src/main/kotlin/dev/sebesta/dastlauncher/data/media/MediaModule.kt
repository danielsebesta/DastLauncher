package dev.sebesta.dastlauncher.data.media

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.time.Instant
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface MediaModule {
    @Binds
    fun mediaPlaybackRepository(repository: AndroidMediaPlaybackRepository): MediaPlaybackRepository

    @Binds
    fun notificationListenerProvider(provider: AndroidNotificationListenerProvider): NotificationListenerProvider

    @Binds
    fun mediaSessionGateway(gateway: MediaSessionManagerGateway): MediaSessionGateway

    companion object {
        @Provides
        @Singleton
        @MediaScope
        fun mediaScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

        @Provides
        @Singleton
        fun mediaClock(): () -> Instant = Instant::now
    }
}
