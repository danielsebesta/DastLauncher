package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class IconPrefetchQueueTest {
    private fun ids(prefix: String, count: Int) = (1..count).map { AppEntryId("$prefix.$it", "Main", 0) }

    @Test
    fun `warmup waits until the shown shape and palette are known`() = runTest {
        val fetched = mutableListOf<AppEntryId>()
        val queue = IconPrefetchQueue(backgroundScope, { batch, _ -> fetched += batch }, batchSize = 2)

        queue.submitWarmup(ids("all", 3), 120)
        runCurrent()
        assertTrue(fetched.isEmpty())

        queue.releaseWarmup()
        runCurrent()
        assertEquals(ids("all", 3), fetched)
    }

    @Test
    fun `visible rows jump ahead of the warmup and the warmup resumes where it paused`() = runTest {
        val fetched = mutableListOf<AppEntryId>()
        val firstBatchStarted = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val queue = IconPrefetchQueue(
            backgroundScope,
            { batch, _ ->
                if (batch.first().packageName == "all.1") {
                    firstBatchStarted.complete(Unit)
                    release.await()
                }
                fetched += batch
            },
            batchSize = 2,
        )
        queue.releaseWarmup()
        queue.submitWarmup(ids("all", 4), 120)
        runCurrent()
        assertTrue(firstBatchStarted.isCompleted)

        queue.submitVisible(ids("row", 1), 120)
        release.complete(Unit)
        runCurrent()

        assertEquals(ids("all", 2) + ids("row", 1) + ids("all", 4).drop(2), fetched)
    }

    @Test
    fun `a newer visible window replaces the one still waiting`() = runTest {
        val fetched = mutableListOf<AppEntryId>()
        val queue = IconPrefetchQueue(backgroundScope, { batch, _ -> fetched += batch }, batchSize = 2)

        queue.submitVisible(ids("old", 2), 120)
        queue.submitVisible(ids("new", 2), 120)
        runCurrent()

        assertEquals(ids("new", 2), fetched)
    }
}
