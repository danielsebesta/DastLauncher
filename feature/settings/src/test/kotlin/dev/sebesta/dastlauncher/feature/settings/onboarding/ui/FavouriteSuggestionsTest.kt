package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Test

class FavouriteSuggestionsTest {
    @Test
    fun suggestsTheEssentialsThePhoneHasInAFixedOrder() {
        val suggested = FavouriteSuggestions.of(
            listOf(
                entry("com.android.chrome", "Browser"),
                entry("com.google.android.apps.messaging", "Messages"),
                entry("com.android.dialer", "Phone"),
                entry("com.example.maps", "Maps"),
            ),
        )

        assertEquals(
            listOf("com.android.dialer", "com.google.android.apps.messaging", "com.android.chrome"),
            suggested.map { it.packageName },
        )
    }

    @Test
    fun suggestsNothingThePhoneDoesNotHave() {
        val suggested = FavouriteSuggestions.of(listOf(entry("com.example.maps", "Maps")))

        assertEquals(emptyList<AppEntryId>(), suggested)
    }

    @Test
    fun suggestsAtMostFour() {
        val suggested = FavouriteSuggestions.of(
            listOf(
                entry("com.android.dialer", "Phone"),
                entry("com.android.mms", "Messages"),
                entry("com.android.camera", "Camera"),
                entry("com.android.chrome", "Browser"),
                entry("com.google.android.dialer", "Call"),
            ),
        )

        assertEquals(FavouriteSuggestions.LIMIT, suggested.size)
        // One suggestion per job: the second dialer does not take the browser's place.
        assertEquals(listOf("Phone", "Messages", "Camera", "Browser"), suggested.map { it.activityName })
    }

    @Test
    fun theSystemDefaultWinsOverAWellKnownFallback() {
        val suggested = FavouriteSuggestions.of(
            entries = listOf(
                entry("com.android.dialer", "Phone"),
                entry("org.example.caller", "Caller"),
            ),
            defaultPackages = listOf("org.example.caller", null, null, null),
        )

        assertEquals(listOf("org.example.caller"), suggested.map { it.packageName })
    }

    @Test
    fun aMissingSystemDefaultFallsBackToTheWellKnownPackages() {
        val suggested = FavouriteSuggestions.of(
            entries = listOf(entry("com.android.dialer", "Phone")),
            defaultPackages = listOf("org.example.absent", null, null, null),
        )

        assertEquals(listOf("com.android.dialer"), suggested.map { it.packageName })
    }

    @Test
    fun prefersThePersonalAppOverTheWorkOne() {
        val personal = entry("com.android.dialer", "Phone", serial = 0, kind = ProfileKind.Personal)
        val work = entry("com.android.dialer", "Phone", serial = 10, kind = ProfileKind.Work)

        assertEquals(listOf(personal.id), FavouriteSuggestions.of(listOf(work, personal)))
    }

    private fun entry(
        packageName: String,
        activityName: String,
        serial: Long = 0,
        kind: ProfileKind = ProfileKind.Personal,
    ) = AppEntry(
        id = AppEntryId(packageName = packageName, activityName = activityName, profileSerial = serial),
        label = activityName,
        profileKind = kind,
        section = activityName.take(1),
    )
}
