package dev.sebesta.dastlauncher.core.datastore

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Fails when production code creates a persistent store that no [ResettableStore] is registered for, because the
 * install-ID guard would then keep that store's data from another install.
 *
 * To make it pass, register the store as the KDoc of [ResettableStore] describes. Create the store with a literal or
 * a `const val` name and register it with the same name constant.
 */
class StoreRegistrationTest {
    @Test
    fun everyPersistentStoreInTheSourceTreeIsRegistered() {
        val scan = StoreSourceScanner.scan(productionSources())

        assertEquals(emptyList<String>(), scan.problems)
    }

    @Test
    fun theScanSeesTheStoresThatExist() {
        val scan = StoreSourceScanner.scan(productionSources())

        val names = scan.sites.mapNotNull { it.name }.toSet()
        assertTrue("found only $names", names.containsAll(setOf("settings", "web_engine", "library", "onboarding")))
    }

    @Test
    fun anUnregisteredStoreIsReported() {
        val scan = StoreSourceScanner.scan(
            mapOf(
                "a/src/main/Store.kt" to """
                    private const val NAME = "history.db"
                    fun open(context: Context) = Room.databaseBuilder<HistoryDatabase>(context, NAME).build()
                """.trimIndent(),
            ),
        )

        assertEquals(1, scan.problems.size)
        assertTrue(scan.problems.single().contains("'history'"))
    }

    @Test
    fun aRegisteredStoreIsAccepted() {
        val scan = StoreSourceScanner.scan(
            mapOf(
                "a/src/main/Store.kt" to """
                    internal const val NAME = "history"
                    val Context.store by preferencesDataStore(name = NAME)
                """.trimIndent(),
                "b/src/main/Module.kt" to """
                    fun reset(context: Context) = ResettableStores.dataStore(NAME, context.store)
                """.trimIndent(),
            ),
        )

        assertEquals(emptyList<String>(), scan.problems)
    }

    @Test
    fun eachKindOfStoreIsRecognised() {
        val kinds = StoreSourceScanner.scan(
            mapOf(
                "a/src/main/Kinds.kt" to """
                    val a by preferencesDataStore("one")
                    fun b(c: Context) = c.getSharedPreferences("two", 0)
                    fun d(c: Context) = Room.databaseBuilder<Db>(c, "three.db")
                    fun e(c: Context) = c.dataStoreFile("four.preferences_pb")
                """.trimIndent(),
            ),
        ).sites.associate { it.name to it.creation }

        assertEquals(
            mapOf(
                "one" to "preferencesDataStore",
                "two" to "getSharedPreferences",
                "three" to "Room.databaseBuilder",
                "four" to "dataStoreFile",
            ),
            kinds,
        )
    }

    @Test
    fun aFactoryStoreWithoutAReadableNameIsReported() {
        val scan = StoreSourceScanner.scan(
            mapOf("a/src/main/F.kt" to "val s = PreferenceDataStoreFactory.create { somewhere() }"),
        )

        assertEquals(1, scan.problems.size)
    }

    @Test
    fun commentsAndLiteralsAreNotStores() {
        val sources = mapOf(
            "a/src/main/Doc.kt" to """
                /** Use preferencesDataStore("x") for it. */
                // Room.databaseBuilder<Db>(context, "y")
                val mime = "image/*"
                val quote = '"'
            """.trimIndent(),
        )

        assertEquals(emptyList<String>(), StoreSourceScanner.scan(sources).sites)
    }

    // The factories take the name as a parameter; every call site of them is what the scan matches.
    private fun productionSources() = StoreSourceScanner.mainSources(repositoryRoot())
        .filterKeys { !it.endsWith("/ResettableStores.kt") }

    private fun repositoryRoot(): File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "settings.gradle.kts").isFile }
}
