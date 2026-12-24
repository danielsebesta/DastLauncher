package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShortcutLookTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun pinnedIconsFollowTheChosenIconStyle() = runTest {
        val settings = FakeSettingsRepository()
        val viewModel = testHomeViewModel(settings)
        advanceUntilIdle()

        listOf(
            AppearanceSettings(originalIcons = true),
            AppearanceSettings(originalIcons = true, iconShape = AppIconShape.SoftBurst),
            AppearanceSettings(iconTweaks = IconTweaks(invert = true)),
        ).forEach { chosen ->
            settings.appearanceState.value = chosen
            advanceUntilIdle()

            assertEquals(ShortcutLook(chosen), viewModel.shortcutLook.value)
        }
    }
}
