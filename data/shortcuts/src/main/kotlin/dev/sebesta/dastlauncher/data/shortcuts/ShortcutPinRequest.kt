package dev.sebesta.dastlauncher.data.shortcuts

import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.graphics.Bitmap
import dev.sebesta.dastlauncher.data.widgets.WidgetPinDestination

internal class ShortcutPinRequest(
    private val request: LauncherApps.PinItemRequest,
    private val info: ShortcutInfo,
    private val launcherApps: LauncherApps,
    private val densityDpi: Int,
    profiles: PinProfiles,
) : IncomingPinRequest {
    override val kind = PinRequestKind.Shortcut
    override val packageName: String = info.`package`
    override val itemId: String = info.id
    override val profileKind = profiles.kindOf(info.userHandle)
    override val profileSerial = profiles.serialOf(info.userHandle)
    override val label: String = info.shortLabel?.toString().orEmpty()
    override val requestingAppLabel: String = profiles.appLabel(packageName, info.userHandle)

    override fun isValid(): Boolean = request.isValid

    override fun icon(sizePx: Int): Bitmap? = try {
        launcherApps.getShortcutIconDrawable(info, densityDpi)?.toCircleBitmap(sizePx)
    } catch (_: SecurityException) {
        null
    } catch (_: IllegalStateException) {
        null
    }

    override suspend fun accept(destination: WidgetPinDestination?): PinAccept = try {
        if (request.accept()) PinAccept.Accepted else PinAccept.Refused
    } catch (_: IllegalStateException) {
        PinAccept.Refused
    }

    override fun toString(): String = "ShortcutPinRequest(profileKind=$profileKind)"
}
