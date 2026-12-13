/*
 * Copyright 2026 ARK-Launcher contributors
 * Modified by DastLauncher contributors, 2026:
 * merged the profile and app-listing interfaces, keyed profiles by serial number, renamed into DastLauncher's
 * packages.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package dev.sebesta.dastlauncher.data.apps

import kotlinx.coroutines.flow.Flow
import java.util.Locale

/**
 * The parts of the system the app index reads, behind an interface so the index can be tested with a fake. Profiles
 * are addressed by serial number. Calls block and may throw; the index calls them off the main thread and treats a
 * throw as "could not read".
 */
internal interface AppPlatform {
    val ownPackageName: String

    /** The device runs Android 15+, the first version with a Private Space. A fixed fact of the device. */
    val supportsPrivateSpace: Boolean

    /** Every profile DastLauncher can access, the personal one included. */
    fun profiles(): List<PlatformProfile>

    /** The launcher activities of a profile, or of one package in it when [packageName] is set. */
    fun activities(profileSerial: Long, packageName: String? = null): List<PlatformActivity>

    /** The system language list, which sorting follows rather than DastLauncher's own UI language. */
    fun locales(): List<Locale>

    /**
     * Pauses or resumes a profile. Returns whether the system changed it at once; false means it shows its own
     * confirmation first. Throws a [SecurityException] unless DastLauncher is the foreground home app.
     */
    fun requestQuietMode(profileSerial: Long, enabled: Boolean): Boolean

    /**
     * Package, profile and language events. Cold: each collector registers its own callbacks, and the first event is
     * [PlatformEvent.Listening], because whatever changed before registration was not heard.
     */
    fun events(): Flow<PlatformEvent>
}
