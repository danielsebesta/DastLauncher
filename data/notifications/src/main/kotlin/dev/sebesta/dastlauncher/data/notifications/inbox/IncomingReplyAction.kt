/*
 * Copyright 2026 Mohammed Faiz Hussain (Lumen)
 * Modified by DastLauncher contributors, 2026:
 * the first free-form RemoteInput of a notification action is captured with its intent (Lumen's NoticeAction
 * mapping in Media.kt), renamed into DastLauncher's packages and kept apart from the standard action buttons.
 * Lumen's bundled font and Open-Meteo weather data are not taken.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */
package dev.sebesta.dastlauncher.data.notifications.inbox

import android.app.PendingIntent
import android.app.RemoteInput

internal data class IncomingReplyAction(
    val id: String,
    val label: String,
    val intent: PendingIntent,
    val remoteInput: RemoteInput,
    val choices: List<String> = remoteInput.choices?.map(CharSequence::toString).orEmpty(),
) {
    override fun toString(): String =
        "IncomingReplyAction(labelChars=${label.length}, inputKeyChars=${remoteInput.resultKey?.length ?: 0}, " +
            "inputLabelChars=${remoteInput.label?.length ?: 0}, choices=${choices.size})"
}
