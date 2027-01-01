package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class SharedPreferencesOnboardingPreferencesTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun clearPreferences() {
        context.deleteSharedPreferences(ONBOARDING_PREFERENCES)
    }

    @Test
    fun aFinishedGuideStaysFinishedInANewInstance() = runTest {
        SharedPreferencesOnboardingPreferences(context).markFinished()

        assertTrue(SharedPreferencesOnboardingPreferences(context).isFinished.first())
    }

    @Test
    fun theGuideIsNotFinishedOnAFreshInstall() = runTest {
        assertFalse(SharedPreferencesOnboardingPreferences(context).isFinished.first())
    }
}
