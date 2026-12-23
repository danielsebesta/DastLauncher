package dev.sebesta.dastlauncher.crash

import android.app.Application
import androidx.core.app.CoreComponentFactory

class DastAppComponentFactory : CoreComponentFactory() {
    override fun instantiateApplication(cl: ClassLoader, className: String): Application =
        if (CrashGuard.isCrashProcessName(Application.getProcessName())) {
            Application()
        } else {
            super.instantiateApplication(cl, className)
        }
}
