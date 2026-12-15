package dev.sebesta.dastlauncher.feature.settings

import android.os.Build
import javax.inject.Inject

internal class SystemDeviceSdk @Inject constructor() : DeviceSdk {
    override fun sdkInt(): Int = Build.VERSION.SDK_INT
}
