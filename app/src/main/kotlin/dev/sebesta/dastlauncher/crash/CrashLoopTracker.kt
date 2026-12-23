package dev.sebesta.dastlauncher.crash

import java.io.File
import java.io.IOException

internal class CrashLoopTracker(private val directory: File) {
    private val historyFile = File(directory, HISTORY_NAME)
    private val lastShownFile = File(directory, LAST_SHOWN_NAME)
    private val reportFile = File(directory, REPORT_NAME)

    @Synchronized
    fun recordCrash(nowMillis: Long, report: String): Boolean {
        val recent = readTimestamps().filter { nowMillis - it in 0..WINDOW_MS } + nowMillis
        val lastShown = readLong(lastShownFile)
        val cooledDown = lastShown == null || nowMillis - lastShown >= COOLDOWN_MS || nowMillis < lastShown
        writeSafely(reportFile, report)
        writeSafely(historyFile, recent.joinToString("\n"))
        return recent.size >= TRIGGER_COUNT && cooledDown
    }

    @Synchronized
    fun markShown(nowMillis: Long) {
        writeSafely(lastShownFile, nowMillis.toString())
    }

    fun readReport(): String = try {
        if (reportFile.isFile) reportFile.readText(Charsets.UTF_8) else ""
    } catch (_: IOException) {
        ""
    } catch (_: SecurityException) {
        ""
    }

    fun clearHistory() {
        try {
            historyFile.delete()
            lastShownFile.delete()
        } catch (_: SecurityException) {
            Unit
        }
    }

    private fun readTimestamps(): List<Long> = try {
        if (!historyFile.isFile) {
            emptyList()
        } else {
            historyFile.readLines(Charsets.UTF_8).mapNotNull { it.trim().toLongOrNull() }
        }
    } catch (_: IOException) {
        emptyList()
    } catch (_: SecurityException) {
        emptyList()
    }

    private fun readLong(file: File): Long? = try {
        if (file.isFile) file.readText(Charsets.UTF_8).trim().toLongOrNull() else null
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    }

    private fun writeSafely(file: File, content: String) {
        try {
            directory.mkdirs()
            val temp = File(directory, "${file.name}.tmp")
            temp.writeText(content, Charsets.UTF_8)
            if (!temp.renameTo(file)) {
                file.writeText(content, Charsets.UTF_8)
                temp.delete()
            }
        } catch (_: IOException) {
            return
        } catch (_: SecurityException) {
            return
        }
    }

    companion object {
        const val DIRECTORY_NAME = "crash_recovery"
        const val TRIGGER_COUNT = 2
        const val WINDOW_MS = 60_000L
        const val COOLDOWN_MS = 5_000L
        private const val HISTORY_NAME = "history.txt"
        private const val LAST_SHOWN_NAME = "last_shown.txt"
        private const val REPORT_NAME = "last_crash.txt"
    }
}
