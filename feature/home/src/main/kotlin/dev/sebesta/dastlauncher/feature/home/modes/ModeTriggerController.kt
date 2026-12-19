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

/*
 * Android side of mode triggers. Strictly offline: no INTERNET, no
 * location, no polling, no foreground service, no exact-alarm permission.
 *
 * NFC is foreground-only in v1 (D8): reader mode is enabled from home's
 * onResume and disabled on onPause (see ModeLifecycleEffect), so a tag tap
 * with the launcher in the background does nothing. The tag id is compared
 * in memory and, when binding, stored in the mode row; it is never logged
 * and never enters a backup.
 *
 * Schedule: evaluated on home start and on mode/settings change by
 * ModeLifecycleController, plus one inexact alarm at the next boundary
 * (D13). The alarm intent names ModeBoundaryReceiver explicitly, which is
 * declared exported=false: only this app (through its own PendingIntent)
 * can deliver it. Timezone/clock changes re-evaluate while home is
 * foreground and on the next home start; the alarm is recomputed then.
 */

/** Whether this device can read NFC tags at all; without it the settings row is hidden, not dead. */
fun nfcAvailable(context: Context): Boolean = NfcAdapter.getDefaultAdapter(context) != null

/**
 * Foreground NFC dispatch for [activity]. [start] is called from onResume
 * and [stop] from onPause by ModeLifecycleEffect; both are idempotent so a
 * repeated lifecycle callback cannot stack reader sessions. [onTag]
 * receives the tag id as lowercase hex on a binder thread; the caller
 * marshals it to the main thread and the pure state machine decides what
 * it means (held tag, manual pin, unknown tag).
 */
class ModeNfcReader(
    private val activity: Activity,
    private val onTag: (String) -> Unit,
) : NfcAdapter.ReaderCallback {
    private val adapter: NfcAdapter? = NfcAdapter.getDefaultAdapter(activity)

    var isRunning: Boolean = false
        private set

    /** Enables reader mode; false when there is no adapter or NFC is switched off. */
    fun start(): Boolean {
        if (isRunning) return true
        val adapter = adapter ?: return false
        if (!adapter.isEnabled) return false
        val options = Bundle().apply {
            // Presence check delay keeps a held tag from re-firing as a
            // second tap; ModeLifecycle adds a monotonic-time guard on top.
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
            // Activity already gone; reader mode dies with it.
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

/** Arms the single inexact boundary alarm, or cancels it when nothing is scheduled. */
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
        // Minute-level honesty is enough for a launcher mode, so this is
        // deliberately inexact: setAndAllowWhileIdle needs no
        // SCHEDULE_EXACT_ALARM permission, does not wake the device for an
        // exact minute, and a late delivery only delays the switch because
        // the receiver re-derives the active mode from the clock. The
        // trigger is truncated to the boundary minute; Doze may batch it
        // later, which the settings summary wording already allows for.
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
        // Explicit component: the receiver is exported=false, so only this
        // PendingIntent (sent with our own identity by AlarmManager) can
        // reach it. No other app can spoof a boundary, and the intent
        // carries no extras to trust.
        val intent = Intent(context, ModeBoundaryReceiver::class.java).setAction(ACTION)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags)
    }

    private const val REQUEST_CODE: Int = 0x4D4F44 // "MOD"
    private const val MINUTES_PER_HOUR: Int = 60
}

/** Outcome of one wallpaper apply, reported back to the state machine. */
data class WallpaperApplyResult(
    val applied: Boolean,
    /** A pre-mode wallpaper capture is held and can be restored on exit. */
    val captureHeld: Boolean,
)

/**
 * Wallpaper apply/restore for a mode (D12: apply on entry, restore the
 * pre-mode wallpaper on exit). Restore reliability is OEM-dependent: the
 * previous wallpaper is captured best-effort (wallpaper file first, then
 * the drawable; both are permission-gated or unavailable on some OEMs and
 * Android versions), and where capture is impossible, exit leaves the mode
 * wallpaper in place rather than guessing. The capture is memory-only, so
 * a reboot loses it and restore is honestly unavailable afterwards; the
 * next mode entry captures whatever is current then. This needs a
 * physical-device check per OEM and is never claimed from unit tests.
 * The reference is a device-local URI from the system picker, stored only
 * in the mode row, never in a backup. Only the system (home) wallpaper is
 * touched, never the lock-screen wallpaper.
 *
 * Call from a background dispatcher; the controller serialises calls.
 */
// SET_WALLPAPER is declared by the modes settings manifest and merges into the app; the two
// read calls below are guarded by runCatching because only a privileged app may hold their permission.
@SuppressLint("MissingPermission")
class ModeWallpaperApplier(private val context: Context) {
    private var previous: Bitmap? = null
    private var appliedForModeId: String? = null

    val captureHeld: Boolean get() = previous != null

    /**
     * Applies [wallpaperRef] for [modeId]. When [captureFirst] is true the
     * current wallpaper is captured before applying; mode-to-mode moves
     * pass false so the original pre-mode capture is kept.
     */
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

    /** Restores the captured pre-mode wallpaper; false when none could be captured. */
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
        // Wallpaper file first: it is the actual current image where the
        // platform hands it out. Drawable second: on some OEMs it is a
        // stock image rather than the user's, which is why capture stays
        // best-effort and restore is never promised in the UI.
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
        // The bounds pass may have moved the file position; rewind before
        // the real decode, and give up quietly where that is refused.
        if (runCatching { Os.lseek(descriptor, 0L, OsConstants.SEEK_SET) }.isFailure) return null
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeFileDescriptor(descriptor, null, options)
    }

    companion object {
        /** Android 13+ wallpaper read is permission-gated on some OEMs; capture is best-effort. */
        val captureMayBeUnavailable: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    }
}
