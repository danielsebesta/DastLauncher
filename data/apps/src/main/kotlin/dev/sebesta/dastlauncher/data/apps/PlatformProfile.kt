/*
 * Copyright 2026 ARK-Launcher contributors
 * Modified by DastLauncher contributors, 2026:
 * replaced the badge heuristic with the spec's profile kinds and added the system's hide-when-locked setting.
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

import dev.sebesta.dastlauncher.core.model.ProfileKind

/**
 * One profile as the system reports it now. [isHiddenWhenLocked] is the system's own setting for the private profile
 * (Android 16+), null where it cannot be read.
 */
internal data class PlatformProfile(
    val serial: Long,
    val kind: ProfileKind,
    val isQuietModeEnabled: Boolean,
    val isHiddenWhenLocked: Boolean? = null,
)
