package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The setup-card dismissal really is kept in the onboarding preferences file, across instances. */
@RunWith(RobolectricTestRunner::class)
internal class SharedPreferencesOnboardingPreferencesTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun clearPreferences() {
        context.deleteSharedPreferences(ONBOARDING_PREFERENCES)
    }

    @Test
    fun aDismissedCardStaysDismissedInANewInstance() = runTest {
        val first = SharedPreferencesOnboardingPreferences(context)

        first.dismissSetupCard(SetupCard.Features)

        assertEquals(setOf(SetupCard.Features), first.dismissedSetupCards.first())
        assertEquals(
            setOf(SetupCard.Features),
            SharedPreferencesOnboardingPreferences(context).dismissedSetupCards.first(),
        )
    }

    @Test
    fun nothingIsDismissedOnAFreshInstall() = runTest {
        assertTrue(SharedPreferencesOnboardingPreferences(context).dismissedSetupCards.first().isEmpty())
    }
}
