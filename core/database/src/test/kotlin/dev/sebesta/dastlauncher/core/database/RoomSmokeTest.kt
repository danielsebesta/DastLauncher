package dev.sebesta.dastlauncher.core.database

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Proves that KSP generates a working Room 3 database with the current toolchain. */
@RunWith(RobolectricTestRunner::class)
class RoomSmokeTest {
    private val database = Room
        .inMemoryDatabaseBuilder<SmokeDatabase>(ApplicationProvider.getApplicationContext<Context>())
        .build()

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertedRowIsReadBack() = runTest {
        val row = SmokeEntity(id = 1, label = "toolchain")

        database.smokeDao().insert(row)

        assertEquals(listOf(row), database.smokeDao().getAll())
    }
}
