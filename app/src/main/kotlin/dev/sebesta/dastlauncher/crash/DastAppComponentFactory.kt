package dev.sebesta.dastlauncher.crash

import android.app.AppComponentFactory
import android.app.Application

class DastAppComponentFactory : AppComponentFactory() {
    override fun instantiateApplication(cl: ClassLoader, className: String): Application =
        if (CrashGuard.isCrashProcessName(Application.getProcessName())) {
            Application()
        } else {
            super.instantiateApplication(cl, className)
        }
}
