# Weather provider protocol

DastLauncher has no internet access and never fetches weather itself. A
weather app the user chooses can push the current conditions to the launcher,
which caches the last valid update and shows it in the glance for up to
3 hours. This document is the contract a provider app implements.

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
DastLauncher hides data older than 3 hours, so a provider that stops sending
simply disappears from the glance.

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
