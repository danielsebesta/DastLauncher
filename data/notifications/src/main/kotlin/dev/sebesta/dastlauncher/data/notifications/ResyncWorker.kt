package dev.sebesta.dastlauncher.data.notifications

import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.TimeUnit

internal class ResyncWorker(private val delayMs: Long, private val pass: () -> Unit) {
    private val executor = Executors.newSingleThreadScheduledExecutor()
    private val rebuilds = RebuildCoalescer()

    fun request() {
        if (rebuilds.offer()) schedule()
    }

    fun stop() {
        executor.shutdownNow()
    }

    private fun schedule() {
        try {
            executor.schedule(::runPass, delayMs, TimeUnit.MILLISECONDS)
        } catch (_: RejectedExecutionException) {
            rebuilds.reset()
        }
    }

    private fun runPass() {
        var finished = false
        try {
            pass()
            finished = true
        } finally {
            if (!finished) rebuilds.reset()
        }
        if (rebuilds.passDone()) schedule()
    }
}
