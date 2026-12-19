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

internal interface AppPlatform {
    val ownPackageName: String

    val supportsPrivateSpace: Boolean

    fun profiles(): List<PlatformProfile>

    fun activities(profileSerial: Long, packageName: String? = null): List<PlatformActivity>

    fun locales(): List<Locale>

    fun requestQuietMode(profileSerial: Long, enabled: Boolean): Boolean

    fun events(): Flow<PlatformEvent>
}
