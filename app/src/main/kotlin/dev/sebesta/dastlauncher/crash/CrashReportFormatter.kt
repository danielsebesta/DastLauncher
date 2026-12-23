package dev.sebesta.dastlauncher.crash

import java.util.Collections
import java.util.IdentityHashMap

internal object CrashReportFormatter {
    private const val MAX_CAUSES = 8
    private const val MAX_FRAMES_PER_CAUSE = 60

    fun format(
        throwable: Throwable,
        versionName: String,
        versionCode: Long,
        manufacturer: String,
        model: String,
        sdkInt: Int,
    ): String = buildString {
        appendLine("DastLauncher $versionName ($versionCode)")
        appendLine("Device: $manufacturer $model (API $sdkInt)")
        val seen = Collections.newSetFromMap(IdentityHashMap<Throwable, Boolean>())
        var current: Throwable? = throwable
        var depth = 0
        while (current != null && depth < MAX_CAUSES && seen.add(current)) {
            appendLine()
            if (depth == 0) {
                appendLine(current.javaClass.name)
            } else {
                appendLine("Caused by: ${current.javaClass.name}")
            }
            val frames = current.stackTrace
            val limit = minOf(frames.size, MAX_FRAMES_PER_CAUSE)
            for (index in 0 until limit) {
                val frame = frames[index]
                val file = frame.fileName ?: "Unknown"
                appendLine("  at ${frame.className}.${frame.methodName}($file:${frame.lineNumber})")
            }
            if (frames.size > limit) {
                appendLine("  ... ${frames.size - limit} more")
            }
            current = current.cause
            depth++
        }
    }.trimEnd()
}
