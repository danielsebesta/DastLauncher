package dev.sebesta.dastlauncher.data.shortcuts

import android.graphics.Bitmap
import dev.sebesta.dastlauncher.data.widgets.WidgetPinDestination

interface IncomingPinRequest {
    val kind: PinRequestKind

    val packageName: String

    val itemId: String

    val profileKind: PinProfileKind
    val profileSerial: Long

    val label: String

    val requestingAppLabel: String

    fun isValid(): Boolean

    fun icon(sizePx: Int): Bitmap?

    suspend fun accept(destination: WidgetPinDestination?): PinAccept
}
