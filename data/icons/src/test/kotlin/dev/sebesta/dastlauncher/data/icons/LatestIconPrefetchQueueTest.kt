package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LatestIconPrefetchQueueTest {
    @Test
    fun `new visibility window cancels stale prefetch`() = runTest {
        val firstStarted = CompletableDeferred<Unit>()
        val firstCancelled = CompletableDeferred<Unit>()
        val processed = mutableListOf<AppEntryId>()
        val queue = LatestIconPrefetchQueue(backgroundScope) { ids, _ ->
            if (ids.first().packageName == "com.first") {
                firstStarted.complete(Unit)
                try {
                    awaitCancellation()
                } finally {
                    firstCancelled.complete(Unit)
                }
            }
            processed += ids
        }

        queue.submit(listOf(AppEntryId("com.first", "Main", 0)), 120)
        runCurrent()
        assertTrue(firstStarted.isCompleted)
        queue.submit(listOf(AppEntryId("com.visible", "Main", 0)), 120)
        runCurrent()

        assertTrue(firstCancelled.isCompleted)
        assertEquals(listOf("com.visible"), processed.map { it.packageName })
    }
}
