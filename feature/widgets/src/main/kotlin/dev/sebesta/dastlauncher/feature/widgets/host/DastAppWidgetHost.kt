/*
 * Copyright (C) 2009 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Changes for DastLauncher: a Kotlin host with the fixed [WidgetHostIds.HOST_ID] that creates
 * [DastAppWidgetHostView]s, adapted from the host and view creation pattern in Launcher3's LauncherWidgetHolder.
 */
package dev.sebesta.dastlauncher.feature.widgets.host

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.content.Context

internal class DastAppWidgetHost(
    context: Context,
    private val onProvidersChange: () -> Unit = {},
) : AppWidgetHost(context.applicationContext, WidgetHostIds.HOST_ID) {
    override fun onProvidersChanged() = onProvidersChange()

    override fun onCreateView(
        context: Context,
        appWidgetId: Int,
        appWidget: AppWidgetProviderInfo?,
    ): AppWidgetHostView = DastAppWidgetHostView(context)
}
