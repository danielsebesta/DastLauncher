package dev.sebesta.dastlauncher.crash

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import dev.sebesta.dastlauncher.HomeActivity
import dev.sebesta.dastlauncher.R
import java.io.File

class CrashRecoveryActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tracker = CrashGuard.tracker(this)
        val report = tracker.readReport()
        setContentView(buildContent(tracker, report))
    }

    private fun buildContent(tracker: CrashLoopTracker, report: String): View {
        val scroll = ScrollView(this).apply { isFillViewport = true }
        val padding = dp(this, PADDING_DP)
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding, padding, padding)
        }
        applySystemBarPadding(container, padding)
        container.addView(buildTitle())
        container.addView(buildBody())
        if (report.isNotEmpty()) container.addView(buildReport(report))
        container.addView(buildButton(R.string.crash_retry) { retry(tracker) })
        if (report.isNotEmpty()) {
            container.addView(buildButton(R.string.crash_copy) { copyReport(report) })
        }
        container.addView(buildButton(R.string.crash_reset) { confirmReset() })
        scroll.addView(container)
        return scroll
    }

    private fun buildTitle(): TextView = TextView(this).apply {
        setText(R.string.crash_title)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, TITLE_SP)
        setTypeface(typeface, Typeface.BOLD)
    }

    private fun buildBody(): TextView = TextView(this).apply {
        setText(R.string.crash_body)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, BODY_SP)
        setPadding(0, dp(this@CrashRecoveryActivity, GAP_SMALL_DP), 0, dp(this@CrashRecoveryActivity, GAP_LARGE_DP))
    }

    private fun buildReport(report: String): TextView = TextView(this).apply {
        text = report
        typeface = Typeface.MONOSPACE
        setTextSize(TypedValue.COMPLEX_UNIT_SP, REPORT_SP)
        setTextIsSelectable(true)
        setPadding(0, 0, 0, dp(this@CrashRecoveryActivity, GAP_LARGE_DP))
    }

    private fun buildButton(labelRes: Int, onClick: () -> Unit): Button = Button(this).apply {
        setText(labelRes)
        minHeight = dp(this@CrashRecoveryActivity, MIN_TARGET_DP)
        isAllCaps = false
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply { bottomMargin = dp(this@CrashRecoveryActivity, GAP_SMALL_DP) }
        setOnClickListener { onClick() }
    }

    private fun copyReport(report: String) {
        val clipboard = getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), report))
        Toast.makeText(this, R.string.crash_copied, Toast.LENGTH_SHORT).show()
    }

    private fun retry(tracker: CrashLoopTracker) {
        tracker.clearHistory()
        relaunchHome()
    }

    private fun confirmReset() {
        AlertDialog.Builder(this)
            .setTitle(R.string.crash_reset_confirm_title)
            .setMessage(R.string.crash_reset_confirm_body)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.crash_reset_confirm) { _, _ -> resetAllData() }
            .show()
    }

    private fun resetAllData() {
        val cleared = getSystemService(ActivityManager::class.java)?.clearApplicationUserData() == true
        if (!cleared) {
            listOf(
                cacheDir,
                filesDir,
                noBackupFilesDir,
                File(applicationInfo.dataDir, "databases"),
                File(applicationInfo.dataDir, "shared_prefs"),
            ).forEach { directory -> runCatching { directory.deleteRecursively() } }
            relaunchHome()
        }
    }

    private fun relaunchHome() {
        val intent = Intent(this, HomeActivity::class.java).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK,
        )
        startActivity(intent)
        finish()
    }

    private companion object {
        const val PADDING_DP = 24
        const val GAP_SMALL_DP = 12
        const val GAP_LARGE_DP = 20
        const val MIN_TARGET_DP = 48
        const val TITLE_SP = 22f
        const val BODY_SP = 15f
        const val REPORT_SP = 12f
    }
}

private fun dp(activity: Activity, value: Int): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), activity.resources.displayMetrics).toInt()

@Suppress("DEPRECATION")
private fun applySystemBarPadding(view: View, basePadding: Int) {
    view.setOnApplyWindowInsetsListener { target, insets ->
        val top = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            insets.getInsets(WindowInsets.Type.systemBars()).top
        } else {
            insets.systemWindowInsetTop
        }
        val bottom = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            insets.getInsets(WindowInsets.Type.systemBars()).bottom
        } else {
            insets.systemWindowInsetBottom
        }
        target.setPadding(basePadding, basePadding + top, basePadding, basePadding + bottom)
        insets
    }
}
