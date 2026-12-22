package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Test

class FavouriteSuggestionsTest {
    @Test
    fun suggestsTheEssentialsThePhoneHasInAFixedOrder() {
        val suggested = FavouriteSuggestions.essentials(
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
        val suggested = FavouriteSuggestions.essentials(listOf(entry("com.example.maps", "Maps")))

        assertEquals(emptyList<AppEntryId>(), suggested)
    }

    @Test
    fun suggestsAtMostFour() {
        val suggested = FavouriteSuggestions.essentials(
            listOf(
                entry("com.android.dialer", "Phone"),
                entry("com.android.mms", "Messages"),
                entry("com.android.camera", "Camera"),
                entry("com.android.chrome", "Browser"),
                entry("com.google.android.dialer", "Call"),
            ),
        )

        assertEquals(FavouriteSuggestions.LIMIT, suggested.size)
        assertEquals(listOf("Phone", "Messages", "Camera", "Browser"), suggested.map { it.activityName })
    }

    @Test
    fun theSystemDefaultWinsOverAWellKnownFallback() {
        val suggested = FavouriteSuggestions.essentials(
            entries = listOf(
                entry("com.android.dialer", "Phone"),
                entry("org.example.caller", "Caller"),
            ),
            defaults = listOf(listOf(DefaultApp("org.example.caller"))),
        )

        assertEquals(listOf("org.example.caller"), suggested.map { it.packageName })
    }

    @Test
    fun aMissingSystemDefaultFallsBackToTheWellKnownPackages() {
        val suggested = FavouriteSuggestions.essentials(
            entries = listOf(entry("com.android.dialer", "Phone")),
            defaults = listOf(listOf(DefaultApp("org.example.absent"))),
        )

        assertEquals(listOf("com.android.dialer"), suggested.map { it.packageName })
    }

    @Test
    fun prefersThePersonalAppOverTheWorkOne() {
        val personal = entry("com.android.dialer", "Phone", serial = 0, kind = ProfileKind.Personal)
        val work = entry("com.android.dialer", "Phone", serial = 10, kind = ProfileKind.Work)

        assertEquals(listOf(personal.id), FavouriteSuggestions.essentials(listOf(work, personal)))
    }

    @Test
    fun theActivityThatAnswersPicksTheIconOfAnAppWithSeveral() {
        val suggested = FavouriteSuggestions.essentials(
            entries = listOf(entry("com.android.contacts", "Contacts"), entry("com.android.contacts", "Dialler")),
            defaults = listOf(listOf(DefaultApp("com.android.contacts", "Dialler"))),
        )

        assertEquals(listOf("Dialler"), suggested.map { it.activityName })
    }

    @Test
    fun anAppThatIsTheDefaultForTwoThingsIsSuggestedOnce() {
        val both = listOf(DefaultApp("org.example.talk"))

        val suggested = FavouriteSuggestions.essentials(listOf(entry("org.example.talk", "Talk")), listOf(both, both))

        assertEquals(listOf("org.example.talk"), suggested.map { it.packageName })
    }

    @Test
    fun anAppWithAnIconForEachOfTwoThingsIsSuggestedOnce() {
        val suggested = FavouriteSuggestions.essentials(
            entries = listOf(entry("org.example.talk", "Calls"), entry("org.example.talk", "Texts")),
            defaults = listOf(
                listOf(DefaultApp("org.example.talk", "Calls")),
                listOf(DefaultApp("org.example.talk", "Texts")),
            ),
        )

        assertEquals(listOf("Calls"), suggested.map { it.activityName })
    }

    @Test
    fun aChooserInPlaceOfADefaultGivesWayToTheNextHandler() {
        val suggested = FavouriteSuggestions.essentials(
            entries = listOf(entry("org.example.lens", "Lens")),
            defaults = listOf(emptyList(), emptyList(), listOf(DefaultApp("android"), DefaultApp("org.example.lens"))),
        )

        assertEquals(listOf("org.example.lens"), suggested.map { it.packageName })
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
