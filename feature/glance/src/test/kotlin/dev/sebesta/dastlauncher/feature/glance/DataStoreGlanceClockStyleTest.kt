package dev.sebesta.dastlauncher.feature.glance

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * The clock style kept in the glance preferences file: a style the file names that this build has retired reads as the
 * default and leaves the other keys alone.
 */
internal class DataStoreGlanceClockStyleTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val scope = CoroutineScope(Dispatchers.IO + Job())

    // One write per file: DataStore replaces its file by renaming over it, which a JVM on Windows refuses.
    private fun freshStore(name: String) = PreferenceDataStoreFactory.create(scope = scope) {
        File(folder.root, "$name.preferences_pb")
    }

    @After
    fun tearDown() = scope.cancel()

    @Test
    fun aRetiredStoredStyleReadsAsTheDefaultAndKeepsTheOtherKeys() = runBlocking {
        retired.forEach { stored ->
            val store = freshStore(stored)
            store.edit {
                it[CLOCK_STYLE] = stored
                it[NEXT_EVENT] = true
            }
            val preferences = DataStoreGlancePreferences(store)

            withTimeout(TIMEOUT_MS) { preferences.changes.first { it.nextEvent } }

            assertEquals(stored, GlanceClockStyle.Default, preferences.clockStyle)
        }
    }

    @Test
    fun everyKeptStyleRoundTripsThroughTheFile() = runBlocking {
        GlanceClockStyle.entries.forEach { style ->
            val preferences = DataStoreGlancePreferences(freshStore(style.id))
            preferences.setClockStyle(style)

            withTimeout(TIMEOUT_MS) { preferences.changes.first { it.clockStyle == style } }

            assertEquals(style, preferences.clockStyle)
        }
    }

    private companion object {
        const val TIMEOUT_MS = 5_000L
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val NEXT_EVENT = booleanPreferencesKey("next_event")
        val retired = listOf("outline_two_line", "digit_grid", "vertical_column", "pill", "side_minutes")
    }
}
