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
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface IconsModule {
    @Binds
    fun appIconLoader(loader: PlatformAppIconLoader): AppIconLoader

    @Binds
    fun iconPlatform(platform: AndroidIconPlatform): IconPlatform

    companion object {
        @Provides
        @Singleton
        @AppIconImages
        fun iconImageLoader(
            @ApplicationContext context: Context,
            pipeline: IconPipeline,
            platform: IconPlatform,
            @IoDispatcher dispatcher: CoroutineDispatcher,
        ): ImageLoader = createIconImageLoader(context, pipeline, platform, dispatcher)
    }
}
