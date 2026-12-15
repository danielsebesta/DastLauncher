package dev.sebesta.dastlauncher.data.shortcuts

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface ShortcutsModule {
    @Binds
    fun shortcutRepository(repository: PlatformShortcutRepository): ShortcutRepository

    @Binds
    fun shortcutPlatform(platform: AndroidShortcutPlatform): ShortcutPlatform

    @Binds
    fun pinRequestReader(reader: AndroidPinRequestReader): PinRequestReader

    @Binds
    fun pinFavourites(favourites: LibraryPinFavourites): PinFavourites

    @Binds
    fun pinRequestSession(session: DefaultPinRequestSession): PinRequestSession
}
