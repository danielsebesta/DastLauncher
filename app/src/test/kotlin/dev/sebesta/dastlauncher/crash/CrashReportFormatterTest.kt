package dev.sebesta.dastlauncher.crash

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashReportFormatterTest {
    @Test
    fun reportKeepsTypesFramesAndDeviceWithoutExceptionMessages() {
        val cause = IllegalArgumentException("SECRET_CAUSE_MESSAGE")
        val failure = IllegalStateException("SECRET_TOP_MESSAGE", cause)

        val report = CrashReportFormatter.format(
            throwable = failure,
            versionName = "0.1.5",
            versionCode = 6L,
            manufacturer = "motorola",
            model = "moto g54",
            sdkInt = 35,
        )

        assertTrue(report.contains("DastLauncher 0.1.5 (6)"))
        assertTrue(report.contains("Device: motorola moto g54 (API 35)"))
        assertTrue(report.contains("java.lang.IllegalStateException"))
        assertTrue(report.contains("Caused by: java.lang.IllegalArgumentException"))
        assertTrue(report.contains("CrashReportFormatterTest"))
        assertFalse(report.contains("SECRET_TOP_MESSAGE"))
        assertFalse(report.contains("SECRET_CAUSE_MESSAGE"))
    }

    @Test
    fun cyclicCauseTerminatesCleanly() {
        val first = IllegalStateException("FIRST")
        val second = IllegalArgumentException("SECOND", first)
        first.initCause(second)

        val report = CrashReportFormatter.format(
            throwable = first,
            versionName = "0.1.5",
            versionCode = 6L,
            manufacturer = "Google",
            model = "Pixel",
            sdkInt = 34,
        )

        assertTrue(report.contains("java.lang.IllegalStateException"))
        assertTrue(report.contains("Caused by: java.lang.IllegalArgumentException"))
        assertFalse(report.contains("FIRST"))
        assertFalse(report.contains("SECOND"))
    }
}
