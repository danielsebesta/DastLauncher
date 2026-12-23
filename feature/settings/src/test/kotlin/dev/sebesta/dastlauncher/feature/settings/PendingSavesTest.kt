package dev.sebesta.dastlauncher.feature.settings

import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

class PendingSavesTest {
    @Test
    fun aRestartWaitsForTheChoiceThatIsStillBeingSaved() = runTest {
        val scope = backgroundScope + Job(backgroundScope.coroutineContext[Job])
        val saves = PendingSaves(scope)
        var saved = false
        saves.track {
            scope.launch {
                delay(300)
                saved = true
            }
        }

        saves.await()

        assertTrue(saved)
        assertEquals(300, currentTime)
    }

    @Test
    fun aSaveThatNeverEndsDoesNotBlockTheRestartForever() = runTest {
        val scope = backgroundScope + Job(backgroundScope.coroutineContext[Job])
        val saves = PendingSaves(scope, patience = 2.seconds)
        saves.track { scope.launch { awaitCancellation() } }

        saves.await()

        assertEquals(2_000, currentTime)
    }

    @Test
    fun otherWorkOfTheScreenIsNotWaitedFor() = runTest {
        val scope = backgroundScope + Job(backgroundScope.coroutineContext[Job])
        scope.launch { awaitCancellation() }
        val saves = PendingSaves(scope)
        saves.track { scope.launch { } }

        saves.await()

        assertEquals(0, currentTime)
    }
}
