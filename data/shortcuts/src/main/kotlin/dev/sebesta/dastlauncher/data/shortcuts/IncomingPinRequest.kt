package dev.sebesta.dastlauncher.data.shortcuts

import android.graphics.Bitmap
import dev.sebesta.dastlauncher.data.widgets.WidgetPinDestination

/**
 * One request from another app to pin a shortcut or a widget to the home screen, read from the system's confirm
 * intent. The platform's `PinItemRequest` is final, so this is the seam tests replace.
 *
 * Nothing here is written to disk. Implementations override `toString()` so a label never reaches a log.
 */
interface IncomingPinRequest {
    val kind: PinRequestKind

    /** The package of the shortcut's app, or of the app that publishes the widget. */
    val packageName: String

    /** The shortcut id the app published, or the widget provider's class name. */
    val itemId: String

    val profileKind: PinProfileKind
    val profileSerial: Long

    /** The shortcut's short label, or the widget's label. */
    val label: String

    /** The name of the app that owns the item, which is the app asking for the pin. */
    val requestingAppLabel: String

    /** False once the system cancelled the request or the app withdrew it. */
    fun isValid(): Boolean

    /** The item's icon as a circle, [sizePx] wide. Null when it has none. */
    fun icon(sizePx: Int): Bitmap?

    /**
     * Accepts the request and places it: the system pins a shortcut and it is appended to favourites, a widget is
     * bound to this launcher's host and saved on [destination]. The caller runs this off the main thread.
     */
    suspend fun accept(destination: WidgetPinDestination?): PinAccept
}
