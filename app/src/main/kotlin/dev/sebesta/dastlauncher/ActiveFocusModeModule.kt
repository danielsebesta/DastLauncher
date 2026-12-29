package dev.sebesta.dastlauncher

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.sebesta.dastlauncher.data.library.ActiveFocusMode
import dev.sebesta.dastlauncher.feature.home.modes.ModeLifecycleController
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object ActiveFocusModeModule {
    @Provides
    @Singleton
    fun focusMode(controller: ModeLifecycleController): ActiveFocusMode = controller
}
