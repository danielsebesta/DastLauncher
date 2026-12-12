package dev.sebesta.dastlauncher.data.usagebreaker

import dev.sebesta.dastlauncher.core.model.AppEntryId
import org.junit.Assert.assertEquals
import org.junit.Test

class FlaggedAppsEncodingTest {
    private val id = AppEntryId("com.example.news", "com.example.news.MainActivity", 42L)

    @Test
    fun roundTripsAnEntry() {
        assertEquals(setOf(id), FlaggedAppsEncoding.decode(setOf(FlaggedAppsEncoding.encode(id))))
    }

    @Test
    fun roundTripsASet() {
        val other = id.copy(packageName = "com.example.mail", profileSerial = 10L)
        val ids = setOf(id, other)
        assertEquals(ids, FlaggedAppsEncoding.decode(FlaggedAppsEncoding.encode(ids)))
    }

    @Test
    fun malformedValuesAreSkipped() {
        val stored = setOf(
            FlaggedAppsEncoding.encode(id),
            "no separators",
            "com.example.news/com.example.news.Main",
            "com.example.news/com.example.news.Main/notanumber",
            "/com.example.news.Main/42",
            "com.example.news//42",
            "",
        )
        assertEquals(setOf(id), FlaggedAppsEncoding.decode(stored))
    }

    @Test
    fun emptySetStaysEmpty() {
        assertEquals(emptySet<AppEntryId>(), FlaggedAppsEncoding.decode(emptySet()))
        assertEquals(emptySet<String>(), FlaggedAppsEncoding.encode(emptySet()))
    }
}
