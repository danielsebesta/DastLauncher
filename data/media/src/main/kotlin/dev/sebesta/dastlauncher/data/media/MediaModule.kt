package dev.sebesta.dastlauncher.data.media

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import dev.sebesta.dastlauncher.core.datastore.ResettableStores
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.time.Duration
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

    @Binds
    fun dismissedPlayersStore(store: DataStoreDismissedPlayersStore): DismissedPlayersStore

    @Binds
    fun musicAppRepository(repository: DataStoreMusicAppRepository): MusicAppRepository

    @Binds
    fun musicAppPackageWriter(repository: DataStoreMusicAppRepository): MusicAppPackageWriter

    @Binds
    fun headphoneConnectionSource(source: AndroidHeadphoneConnectionSource): HeadphoneConnectionSource

    companion object {
        @Provides
        @Singleton
        @MediaScope
        fun mediaScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

        @Provides
        @Singleton
        fun mediaClock(): () -> Instant = Instant::now

        @Provides
        @Singleton
        fun pausedDuration(): () -> Duration? = { MediaCardSelector.pausedVisibleDuration }

        @Provides
        @IntoSet
        fun musicAppsResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.dataStore(MUSIC_APPS_STORE, context.musicAppsStore)
    }
}
