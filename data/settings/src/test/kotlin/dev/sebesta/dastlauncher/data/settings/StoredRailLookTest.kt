package dev.sebesta.dastlauncher.data.settings

import androidx.datastore.preferences.core.mutablePreferencesOf
import dev.sebesta.dastlauncher.core.model.RailLook
import org.junit.Assert.assertEquals
import org.junit.Test

class StoredRailLookTest {
    @Test
    fun `a chosen named size keeps full spacing and the rest get the default rail`() {
        mapOf("compact" to 15, "large" to 23).forEach { (name, letterSp) ->
            val stored = mutablePreferencesOf(StoredKeys.LegacyRailSize to name)

            assertEquals(RailLook(letterSp = letterSp, spacingPercent = 100), stored.railLook())
        }
        listOf("default", "unknown").forEach { name ->
            assertEquals(RailLook(), mutablePreferencesOf(StoredKeys.LegacyRailSize to name).railLook())
        }
        assertEquals(RailLook(), mutablePreferencesOf().railLook())
    }

    @Test
    fun `the short rail that moved with the finger becomes tight spacing`() {
        val stored = mutablePreferencesOf(
            StoredKeys.LegacyRailSize to "large",
            StoredKeys.LegacyRailFollowsFinger to true,
        )

        assertEquals(RailLook(letterSp = 23, spacingPercent = 0), stored.railLook())
    }

    @Test
    fun `a new choice replaces the earlier ones`() {
        val stored = mutablePreferencesOf(
            StoredKeys.LegacyRailSize to "large",
            StoredKeys.LegacyRailFollowsFinger to true,
        )

        stored.setRailLook(RailLook(letterSp = 12, spacingPercent = 55))

        assertEquals(RailLook(letterSp = 12, spacingPercent = 55), stored.railLook())
        assertEquals(setOf(StoredKeys.RailLetterSp, StoredKeys.RailSpacing), stored.asMap().keys)
    }

    @Test
    fun `values out of range are narrowed`() {
        val stored = mutablePreferencesOf(StoredKeys.RailLetterSp to 99, StoredKeys.RailSpacing to -5)

        assertEquals(RailLook(letterSp = 24, spacingPercent = 0), stored.railLook())
    }
}
