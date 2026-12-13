package dev.sebesta.dastlauncher.feature.widgets.host

/** The one host id every surface shares, and the request codes of the two system screens a widget add can open. */
object WidgetHostIds {
    const val HOST_ID: Int = 0x44A5

    const val REQUEST_BIND: Int = 1001
    const val REQUEST_CONFIGURE: Int = 1002
}
