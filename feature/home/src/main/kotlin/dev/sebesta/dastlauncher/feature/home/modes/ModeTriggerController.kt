package dev.sebesta.dastlauncher.feature.home.modes

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Build
import android.os.Bundle
import android.system.Os
import android.system.OsConstants
import androidx.core.net.toUri
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeTriggers
import java.time.LocalDateTime
import java.time.ZoneId

fun nfcAvailable(context: Context): Boolean = NfcAdapter.getDefaultAdapter(context) != null

class ModeNfcReader(
    private val activity: Activity,
    private val onTag: (String) -> Unit,
) : NfcAdapter.ReaderCallback {
    private val adapter: NfcAdapter? = NfcAdapter.getDefaultAdapter(activity)

    var isRunning: Boolean = false
        private set

    fun start(): Boolean {
        if (isRunning) return true
        val adapter = adapter ?: return false
        if (!adapter.isEnabled) return false
        val options = Bundle().apply {
            putInt(NfcAdapter.EXTRA_READER_PRESENCE_CHECK_DELAY, PRESENCE_CHECK_DELAY_MS)
        }
        val started = runCatching {
            adapter.enableReaderMode(
                activity,
                this,
                NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B or
                    NfcAdapter.FLAG_READER_NFC_F or NfcAdapter.FLAG_READER_NFC_V or
                    NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK,
                options,
            )
        }.isSuccess
        isRunning = started
        return started
    }

    fun stop() {
        if (!isRunning) return
        isRunning = false
        try {
            adapter?.disableReaderMode(activity)
        } catch (_: IllegalStateException) {
        }
    }

    override fun onTagDiscovered(tag: Tag) {
        val id = tag.id?.joinToString(separator = "") { byte -> "%02x".format(byte) }
        if (!id.isNullOrBlank()) onTag(id)
    }

    private companion object {
        const val PRESENCE_CHECK_DELAY_MS: Int = 1_000
    }
}

object ModeBoundaryAlarm {
    const val ACTION: String = "dev.sebesta.dastlauncher.action.MODE_BOUNDARY"

    fun reschedule(context: Context, modes: List<LauncherMode>, now: LocalDateTime = LocalDateTime.now()) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = pendingIntent(context)
        val minutes = ModeTriggers.minutesUntilNextBoundary(
            modes = modes,
            day = now.dayOfWeek.value,
            minute = now.hour * MINUTES_PER_HOUR + now.minute,
        )
        if (minutes == null) {
            alarmManager.cancel(pending)
            return
        }
        val triggerAt = now.plusMinutes(minutes.toLong())
            .withSecond(0)
            .withNano(0)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
    }

    fun cancel(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(context))
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ModeBoundaryReceiver::class.java).setAction(ACTION)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags)
    }

    private const val REQUEST_CODE: Int = 0x4D4F44
    private const val MINUTES_PER_HOUR: Int = 60
}

data class WallpaperApplyResult(
    val applied: Boolean,
    val captureHeld: Boolean,
)

@SuppressLint("MissingPermission")
class ModeWallpaperApplier(private val context: Context) {
    private var previous: Bitmap? = null
    private var appliedForModeId: String? = null

    val captureHeld: Boolean get() = previous != null

    fun apply(modeId: String, wallpaperRef: String, captureFirst: Boolean): WallpaperApplyResult {
        if (appliedForModeId == modeId) {
            return WallpaperApplyResult(applied = true, captureHeld = captureHeld)
        }
        val manager = WallpaperManager.getInstance(context)
        if (captureFirst && previous == null) {
            previous = captureCurrent(manager)
        }
        val applied = runCatching {
            context.contentResolver.openInputStream(wallpaperRef.toUri())?.use { stream ->
                manager.setStream(stream, null, true, WallpaperManager.FLAG_SYSTEM)
            } != null
        }.getOrDefault(false)
        if (applied) appliedForModeId = modeId
        return WallpaperApplyResult(applied = applied, captureHeld = captureHeld)
    }

    fun restore(): Boolean {
        val bitmap = previous
        appliedForModeId = null
        previous = null
        if (bitmap == null) return false
        return runCatching {
            WallpaperManager.getInstance(context)
                .setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
            true
        }.getOrDefault(false)
    }

    private fun captureCurrent(manager: WallpaperManager): Bitmap? {
        val fromFile = runCatching {
            manager.getWallpaperFile(WallpaperManager.FLAG_SYSTEM)?.use { descriptor ->
                decodeSampled(descriptor.fileDescriptor)
            }
        }.getOrNull()
        if (fromFile != null) return fromFile
        return runCatching {
            (manager.drawable as? BitmapDrawable)?.bitmap
        }.getOrNull()
    }

    private fun decodeSampled(descriptor: java.io.FileDescriptor): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFileDescriptor(descriptor, null, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val metrics = context.resources.displayMetrics
        var sample = 1
        while (
            bounds.outWidth / (sample * 2) >= metrics.widthPixels &&
            bounds.outHeight / (sample * 2) >= metrics.heightPixels
        ) {
            sample *= 2
        }
        if (runCatching { Os.lseek(descriptor, 0L, OsConstants.SEEK_SET) }.isFailure) return null
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeFileDescriptor(descriptor, null, options)
    }

    companion object {
        val captureMayBeUnavailable: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    }
}
