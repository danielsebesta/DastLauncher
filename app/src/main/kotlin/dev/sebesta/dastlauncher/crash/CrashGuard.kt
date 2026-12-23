package dev.sebesta.dastlauncher.crash

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import java.io.File
import kotlin.system.exitProcess

internal object CrashGuard {
    private const val CRASH_PROCESS_SUFFIX = ":crash"

    fun isCrashProcessName(processName: String): Boolean = processName.endsWith(CRASH_PROCESS_SUFFIX)

    fun isCrashProcess(context: Context): Boolean =
        Application.getProcessName() == "${context.packageName}$CRASH_PROCESS_SUFFIX"

    fun tracker(context: Context): CrashLoopTracker =
        CrashLoopTracker(File(context.noBackupFilesDir, CrashLoopTracker.DIRECTORY_NAME))

    fun install(application: Application) {
        if (isCrashProcess(application)) return
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val shown = handleCrash(application, throwable)
            if (shown) {
                Process.killProcess(Process.myPid())
                exitProcess(1)
            } else {
                previous?.uncaughtException(thread, throwable)
            }
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private fun handleCrash(context: Context, throwable: Throwable): Boolean = try {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        val report = CrashReportFormatter.format(
            throwable = throwable,
            versionName = packageInfo.versionName ?: "unknown",
            versionCode = packageInfo.longVersionCode,
            manufacturer = Build.MANUFACTURER ?: "unknown",
            model = Build.MODEL ?: "unknown",
            sdkInt = Build.VERSION.SDK_INT,
        )
        val now = System.currentTimeMillis()
        val tracker = tracker(context)
        val shouldShow = tracker.recordCrash(now, report)
        if (!shouldShow) return false
        val intent = Intent(context, CrashRecoveryActivity::class.java).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK or
                Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS,
        )
        context.startActivity(intent)
        tracker.markShown(now)
        true
    } catch (_: Throwable) {
        false
    }
}
