package dev.sebesta.dastlauncher.feature.widgets

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.os.Process
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetDatabase
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import kotlinx.coroutines.Dispatchers

internal val ExampleProvider = ComponentName("dev.example", "dev.example.Widget")

internal fun providerInfo(
    provider: ComponentName = ExampleProvider,
    configure: ComponentName? = null,
    features: Int = 0,
    resizeMode: Int = 0,
    minResizeHeight: Int = 0,
    maxResizeHeight: Int = 0,
) = AppWidgetProviderInfo().also {
    it.provider = provider
    it.configure = configure
    it.widgetFeatures = features
    it.resizeMode = resizeMode
    it.minResizeHeight = minResizeHeight
    it.maxResizeHeight = maxResizeHeight
}

internal fun selection(info: AppWidgetProviderInfo = providerInfo()) =
    ProviderSelection(info = info, profile = Process.myUserHandle(), label = "Example", heightDp = 120)

internal fun placement(
    uuid: String = "uuid",
    appWidgetId: Int? = 7,
    pending: Boolean = false,
    surface: WidgetSurface = WidgetSurface.HomeInline,
    hostAppKey: String? = null,
) = WidgetPlacement(
    uuid = uuid,
    appWidgetId = appWidgetId,
    provider = WidgetProviderIdentity(ExampleProvider.packageName, ExampleProvider.className),
    profileKind = WidgetProfileKind.Personal,
    profileSerial = 0L,
    surface = surface,
    heightDp = 120,
    savedLabel = "Example",
    isPendingConfig = pending,
    hostAppKey = hostAppKey,
)

internal fun inMemoryDatabase(): WidgetDatabase = Room.inMemoryDatabaseBuilder<WidgetDatabase>(
    ApplicationProvider.getApplicationContext<Context>(),
).setQueryCoroutineContext(Dispatchers.Unconfined).build()
