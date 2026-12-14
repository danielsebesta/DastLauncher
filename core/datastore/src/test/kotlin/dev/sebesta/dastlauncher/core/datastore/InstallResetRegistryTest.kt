package dev.sebesta.dastlauncher.core.datastore

import dev.sebesta.dastlauncher.core.datastore.internal.InstallResetRegistry
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class InstallResetRegistryTest {
    @Test
    fun resetsEveryRegisteredStore() = runTest {
        val first = FakeStore("first")
        val second = FakeStore("second")

        InstallResetRegistry(setOf(first, second)).resetAll()

        assertEquals(listOf(1, 1), listOf(first.resets, second.resets))
    }

    @Test
    fun anEmptyRegistryResetsNothing() = runTest {
        InstallResetRegistry(emptySet()).resetAll()
    }

    @Test
    fun aFailingStoreDoesNotStopTheOthersAndTheFailureIsThrown() {
        val broken = FakeStore("broken", failure = IOException("disk full"))
        val healthy = FakeStore("healthy")

        val error = assertThrows(IllegalStateException::class.java) {
            runBlocking { InstallResetRegistry(setOf(broken, healthy)).resetAll() }
        }

        assertEquals(1, healthy.resets)
        assertTrue(error.message.orEmpty().contains("broken"))
        assertEquals(1, error.suppressed.size)
    }

    @Test
    fun twoStoresWithOneNameAreRefused() {
        assertThrows(IllegalArgumentException::class.java) {
            InstallResetRegistry(setOf(FakeStore("same"), FakeStore("same")))
        }
    }

    @Test
    fun namesAreListedInOrder() {
        assertEquals(listOf("a", "b"), InstallResetRegistry(setOf(FakeStore("b"), FakeStore("a"))).names)
    }

    @Test
    fun resetNamedClearsOnlyTheNamedStores() = runTest {
        val settings = FakeStore("settings")
        val library = FakeStore("library.db")

        InstallResetRegistry(setOf(settings, library)).resetNamed(setOf("settings"))

        assertEquals(1, settings.resets)
        assertEquals(0, library.resets)
    }
}
