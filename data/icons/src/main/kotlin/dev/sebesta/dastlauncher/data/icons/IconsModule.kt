package dev.sebesta.dastlauncher.data.icons

import android.content.Context
import coil3.ImageLoader
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface IconsModule {
    @Binds
    fun appIconLoader(loader: PlatformAppIconLoader): AppIconLoader

    @Binds
    fun appIconPreloader(preloader: PlatformAppIconLoader): AppIconPreloader

    @Binds
    fun iconPlatform(platform: AndroidIconPlatform): IconPlatform

    @Binds
    fun iconPackPlatform(platform: AndroidIconPackPlatform): IconPackPlatform

    @Binds
    fun installedIconPackCatalog(source: IconPackSource): InstalledIconPackCatalog

    companion object {
        @Provides
        @Singleton
        @IconsScope
        fun iconsScope(@IoDispatcher dispatcher: CoroutineDispatcher): CoroutineScope =
            CoroutineScope(SupervisorJob() + dispatcher)

        @Provides
        @Singleton
        fun appFilterDiskCache(@ApplicationContext context: Context): AppFilterDiskCache =
            AppFilterDiskCache(File(context.cacheDir, AppFilterDiskCache.DIRECTORY_NAME))

        @Provides
        @Singleton
        fun iconDiskCache(
            @ApplicationContext context: Context,
            privateProfileGuard: PrivateProfileGuard,
        ): IconDiskCache = IconDiskCache(
            directory = File(context.cacheDir, IconDiskCache.DIRECTORY_NAME),
            isPrivateProfile = privateProfileGuard::isPrivate,
        )

        @Provides
        @Singleton
        @AppIconImages
        fun iconImageLoader(
            @ApplicationContext context: Context,
            pipeline: IconPipeline,
            platform: IconPlatform,
            diskCache: IconDiskCache,
            @IoDispatcher dispatcher: CoroutineDispatcher,
        ): ImageLoader = createIconImageLoader(context, pipeline, platform, dispatcher, diskCache)
    }
}
