package dev.sebesta.dastlauncher.data.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

class ResyncWorkerTest {
    private val passes = AtomicInteger()

    @Test
    fun `stopping while a pass waits runs nothing and throws nothing`() {
        val uncaught = AtomicReference<Throwable>()
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { _, failure -> uncaught.set(failure) }
        try {
            val worker = ResyncWorker(delayMs = 100) { passes.incrementAndGet() }
            worker.request()
            worker.stop()
            worker.request()
            Thread.sleep(250)
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(previous)
        }

        assertNull(uncaught.get())
        assertEquals(0, passes.get())
    }

    @Test
    fun `a burst of changes is read in one pass`() {
        val done = CountDownLatch(1)
        val worker = ResyncWorker(delayMs = 100) {
            passes.incrementAndGet()
            done.countDown()
        }
        worker.request()

        assertTrue(done.await(5, TimeUnit.SECONDS))
        worker.stop()
        assertEquals(1, passes.get())
    }

    @Test
    fun `a change during a pass is read in another pass`() {
        val done = CountDownLatch(2)
        lateinit var worker: ResyncWorker
        worker = ResyncWorker(delayMs = 20) {
            if (passes.incrementAndGet() == 1) worker.request()
            done.countDown()
        }
        worker.request()

        assertTrue(done.await(5, TimeUnit.SECONDS))
        worker.stop()
        assertEquals(2, passes.get())
    }
}
