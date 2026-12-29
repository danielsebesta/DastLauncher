# Weather provider protocol

DastLauncher has no internet access and never fetches weather itself. A
weather app the user chooses can push the current conditions to the launcher,
which caches the last valid update and shows it in the glance for up to
3 hours. This document is the contract a provider app implements.

There are two accepted formats: the DastLauncher payload described below, and
the [Gadgetbridge weather intent](#gadgetbridge-weather-intent) that weather
apps already send to Gadgetbridge.

## Sending an update

Send an explicit broadcast to DastLauncher. The receiver is exported; the
intent must name DastLauncher's package (or the receiver component) so it
reaches the launcher on Android 14 and newer. Debug builds use the package
`dev.sebesta.dastlauncher.debug`.

```kotlin
val intent = Intent("dev.sebesta.dastlauncher.action.WEATHER_UPDATE").apply {
    setPackage("dev.sebesta.dastlauncher")
    putExtra("weatherJson", json)
    putExtra("weatherToken", token) // only when the user set one
}
sendBroadcast(intent)
```

The receiver class is
`dev.sebesta.dastlauncher.feature.glance.weather.WeatherUpdateReceiver`.

Send an update when the weather changes and at most a few times an hour.
DastLauncher hides data older than 3 hours, so if a provider stops sending,
its data disappears from the glance.

## Payload

`weatherJson` is a UTF-8 JSON object, at most 64 KiB. Unknown fields are
ignored, so providers may send more than this version reads.

| Field | Type | Required | Meaning |
|---|---|---|---|
| `version` | number | yes | Protocol version, currently `1` |
| `timestamp` | number | yes | When the weather was measured, epoch milliseconds |
| `temperatureC` | number | yes | Current temperature in degrees Celsius, -60 to 60 |
| `condition` | string | yes | One of `clear`, `cloudy`, `rain`, `snow`, `storm`, `fog` |
| `provider` | string | recommended | Your app's package name |
| `locationLabel` | string | no | Short place name to show, at most 64 characters |
| `tempMinC` | number | no | Today's low in degrees Celsius |
| `tempMaxC` | number | no | Today's high in degrees Celsius |
| `precipProbability` | number | no | Chance of precipitation, 0 to 100 percent |

Do not send coordinates. DastLauncher accepts a place label only and stores
no precise location. Example:

```json
{
  "version": 1,
  "timestamp": 1766736000000,
  "temperatureC": 4.5,
  "condition": "rain",
  "provider": "org.example.weather",
  "locationLabel": "Klatovy",
  "tempMinC": 1.0,
  "tempMaxC": 7.0,
  "precipProbability": 80
}
```

## Gadgetbridge weather intent

The same receiver also accepts the intent weather apps send to Gadgetbridge,
so a provider that already supports Gadgetbridge needs no DastLauncher code:

- Action: `nodomain.freeyourgadget.gadgetbridge.ACTION_GENERIC_WEATHER`
- Extras, in the order DastLauncher reads them: `WeatherJson` (one
  WeatherSpec), `WeatherGz` (a gzipped UTF-8 JSON array of WeatherSpecs), or
  `WeatherSecondaryJson` (the plain array).

DastLauncher takes the first location and converts the spec to its own payload:

| WeatherSpec field | Becomes | Conversion |
|---|---|---|
| `timestamp` | `timestamp` | Seconds to epoch milliseconds |
| `currentTemp` | `temperatureC` | Kelvin to Celsius |
| `todayMinTemp`, `todayMaxTemp` | `tempMinC`, `tempMaxC` | Kelvin to Celsius; `minTemp` and `maxTemp` are read when the daily fields are absent |
| `currentConditionCode` | `condition` | OpenWeatherMap code: 2xx thunderstorm to `storm`, 3xx and 5xx to `rain`, 6xx to `snow`, 7xx to `fog`, `800` to `clear`, 8xx to `cloudy` |
| `currentCondition` | `condition` | Used when the code is missing; matched on words such as `rain`, `snow`, `thunder`, `fog`, `clear`, `cloud` |
| `location` | `locationLabel` | Passed through |

Gadgetbridge documents the format in its
[Weather app support](https://gadgetbridge.org/internals/development/weather-support/)
page. Shared payloads may be up to 256 KiB decompressed because providers
embed full daily and hourly forecasts; larger ones are dropped, so a
malformed gzip cannot exhaust the launcher. The DastLauncher payload above
keeps its own 64 KiB limit.

WeatherSpec has no `provider` field and the broadcast carries no token. If the
user pinned a trusted provider package or set a shared token, Gadgetbridge
updates are dropped; leave both unset to accept them. Providers that support
Gadgetbridge usually discover every installed receiver, so they can target
DastLauncher directly. To try it:

```bash
adb shell am broadcast -a "nodomain.freeyourgadget.gadgetbridge.ACTION_GENERIC_WEATHER" \
  --es WeatherJson '{"timestamp":1766736000,"location":"Klatovy","currentTemp":277.65,"todayMinTemp":274.15,"todayMaxTemp":281.15,"currentCondition":"light rain","currentConditionCode":500}' \
  -p dev.sebesta.dastlauncher.debug
```

## Tested providers

Verified on a physical device (Android 14) against current store releases:

- QuickWeather 2.8.7 works: enable the Gadgetbridge extension and it
  broadcasts to every discovered receiver, DastLauncher included.
- Breezy Weather 6.2.3 works: Settings → External modules → Send Gadgetbridge
  data → pick DastLauncher. It attaches full daily and hourly forecasts,
  which is why shared payloads get the larger 256 KiB cap.
- Tiny Weather Forecast Germany 0.63.4 is not supported: it sends a legacy
  `de.kaffeemitkoffein.broadcast.WEATHERDATA` broadcast carrying a
  `WeatherSpec` Parcelable instead of the Gadgetbridge JSON intent.
- OpenWeatherProvider (LineageOS) is not a broadcast sender at all: it serves
  the LineageOS/CyanogenMod system weather service through a bound Service
  guarded by a signature permission, so it only functions on ROMs that ship
  that framework.

## Trust and the token

Weather is off by default. The user turns it on in DastLauncher settings and
can name one trusted provider package; updates naming a different provider
are then dropped. Android cannot authenticate a broadcast sender, so the
package name is a label, not proof. For real protection the user can set a
shared token in DastLauncher settings and in the provider app; the provider
sends it as the `weatherToken` extra and updates without a matching token are
dropped. Providers should offer a token field and tell the user to set the
same value in both apps.

Payloads that fail validation (wrong version, implausible values, a timestamp
more than 1 hour in the future, an oversized or malformed object) are dropped
silently. The data is display-only: DastLauncher never acts on it, and it is
never written to a backup, a log, or diagnostics. Tapping the weather line
opens the provider app.
