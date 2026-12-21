package dev.sebesta.dastlauncher.data.icons

import android.os.Trace
import java.util.concurrent.atomic.AtomicLong

internal object IconLoadCounters {
    private val fromMemory = AtomicLong()
    private val fromDisk = AtomicLong()
    private val fresh = AtomicLong()

    fun shownFromMemory() = Trace.setCounter("DastIcons.memoryHits", fromMemory.incrementAndGet())

    fun readFromDisk() = Trace.setCounter("DastIcons.diskReads", fromDisk.incrementAndGet())

    fun rendered() = Trace.setCounter("DastIcons.renders", fresh.incrementAndGet())
}
