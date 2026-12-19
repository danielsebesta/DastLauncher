package dev.sebesta.dastlauncher.data.media

internal interface HeadphoneConnectionSource {
    fun start(onConnection: (HeadphoneConnection?) -> Unit)

    fun stop()
}
