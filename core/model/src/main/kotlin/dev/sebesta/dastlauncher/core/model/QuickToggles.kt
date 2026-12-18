package dev.sebesta.dastlauncher.core.model

/*
 * Quick toggles capability model (eight-proposals batch d): for each
 * proposed toggle, whether DastLauncher can honestly flip it directly,
 * can only open the system settings screen that flips it, or cannot
 * offer it at all on this device.
 *
 * This is a pure function of the Android API level plus capability flags
 * the Android layer reads from the platform. It claims a direct toggle
 * only where a public API lets a regular (non-system, non-privileged)
 * app do it. API levels below were verified against the local SDK
 * platform data (`api-versions.xml`, android-37.2) and are stated per
 * toggle; DastLauncher's minSdk is 29, but the classification stays
 * correct below it so the table can be read as documentation.
 *
 * Nothing here performs a toggle, builds an intent or touches Android:
 * the Android layer maps [QuickToggleSettingsDestination] to intents and
 * performs the direct toggles. No INTERNET, no new permission is implied
 * by this model; the one special access it knows about (write-settings
 * for auto-rotate) is a user grant in system settings, never assumed.
 */

/** The proposed toggles, in display order. */
enum class QuickToggle {
    Flashlight,
    AutoRotate,
    Hotspot,
    Vpn,
    BatterySaver,
    AudioOutput,
}

/** How honestly a toggle can be offered on this device. */
enum class QuickToggleCapabilityKind {
    /** A public API lets DastLauncher flip it itself. */
    DirectToggle,

    /** Only the system can flip it; DastLauncher opens its settings screen. */
    SettingsShortcut,

    /** Not offerable on this device; the UI should hide or disable it. */
    Unavailable,
}

/**
 * The system settings screen a [QuickToggleCapabilityKind.SettingsShortcut]
 * opens. The Android layer maps these to intent actions; destinations
 * without a public action constant are marked as such.
 */
enum class QuickToggleSettingsDestination {
    /** `Settings.ACTION_MANAGE_WRITE_SETTINGS` (API 23+): grant write-settings. */
    ManageWriteSettings,

    /**
     * Tether/hotspot settings. There is no public action constant; the
     * Android layer tries `android.settings.TETHER_SETTINGS` and falls
     * back to `Settings.ACTION_WIRELESS_SETTINGS` when no activity
     * resolves it (OEM variance), never crashing on a missing screen.
     */
    TetherSettings,

    /** `Settings.ACTION_VPN_SETTINGS` (API 24+). */
    VpnSettings,

    /** `Settings.ACTION_WIRELESS_SETTINGS`: pre-API-24 VPN fallback. */
    WirelessSettings,

    /** `Settings.ACTION_BATTERY_SAVER_SETTINGS` (API 22+). */
    BatterySaverSettings,

    /** `Settings.ACTION_SOUND_SETTINGS`: output devices live here. */
    SoundSettings,

    /** `Settings.ACTION_DISPLAY_SETTINGS`: auto-rotate fallback. */
    DisplaySettings,
}

/** Why a toggle classified as it did. Shown to the user, never hidden. */
enum class QuickToggleReason {
    /** `CameraManager.setTorchMode` (API 23+) needs no permission. */
    TorchApiAvailable,

    /** No camera unit with a flash, so there is nothing to switch. */
    NoFlashUnit,

    /** Below the API level the platform API was added in. */
    ApiLevelTooOld,

    /** Write-settings access is granted, so the rotation setting is writable. */
    WriteSettingsGranted,

    /**
     * Auto-rotate is `Settings.System.ACCELEROMETER_ROTATION`; writing it
     * needs the write-settings special access (`Settings.System.canWrite`,
     * API 23+), which the user grants on the manage-write-settings screen.
     * Until then the honest offer is that screen, not a dead toggle.
     */
    WriteSettingsNotGranted,

    /**
     * No public API lets a regular app switch the tethering hotspot:
     * `WifiManager.setWifiApEnabled` is not public, `startLocalOnlyHotspot`
     * (API 26+) creates a local-only network without internet sharing and
     * must not be presented as the hotspot, and `TetheringManager`
     * (public only since API 36) requires privileged tethering permission
     * a launcher does not hold.
     */
    HotspotIsSystemControlled,

    /** The device reports no hotspot/tethering support at all. */
    HotspotUnsupported,

    /**
     * A regular app cannot switch another app's VPN. `VpnService.prepare`
     * (API 14+) only consents to the caller's own VPN service, and
     * DastLauncher is strict-offline and runs none, so the honest offer is
     * the system VPN settings screen.
     */
    VpnIsSystemControlled,

    /**
     * Battery saver state is readable (`PowerManager.isPowerSaveMode`,
     * API 21+) but there is no public API to switch it; only the system
     * settings screen (and the system QS tile) can.
     */
    BatterySaverIsSystemControlled,

    /**
     * System-wide media output routing is system-controlled. The public
     * `AudioManager.setCommunicationDevice` (API 31+) only routes the
     * caller's own communication audio, which a launcher does not have,
     * so it must not be claimed as an output switcher.
     */
    AudioOutputIsSystemControlled,

    /** Only one output device exists, so there is nothing to switch to. */
    NoAlternativeAudioOutput,
}

/**
 * What the Android layer read from the platform. Every flag defaults to
 * the conservative value, so an unread capability never upgrades a
 * shortcut into a claimed direct toggle.
 *
 * @property hasFlashUnit a camera with `FLASH_INFO_AVAILABLE` exists.
 * @property flashStrengthMaxLevel `FLASH_INFO_STRENGTH_MAXIMUM_LEVEL`
 *   (API 33+) of that camera, or null when unknown/not applicable.
 * @property canWriteSystemSettings `Settings.System.canWrite` result.
 * @property isHotspotSupported the device offers tethering/hotspot.
 * @property hasAlternativeAudioOutput more than one output device is
 *   currently available (e.g. speaker plus a Bluetooth headset).
 */
data class QuickToggleEnvironment(
    val sdkInt: Int,
    val hasFlashUnit: Boolean = false,
    val flashStrengthMaxLevel: Int? = null,
    val canWriteSystemSettings: Boolean = false,
    val isHotspotSupported: Boolean = false,
    val hasAlternativeAudioOutput: Boolean = false,
)

/**
 * The classification of one toggle.
 *
 * @property settingsDestination set exactly for
 *   [QuickToggleCapabilityKind.SettingsShortcut], null otherwise.
 * @property canReadState the current on/off state is publicly readable,
 *   so the UI may show it even when it cannot flip it. Basis per toggle:
 *   flashlight `TorchCallback` (API 23+), auto-rotate reading
 *   `ACCELEROMETER_ROTATION`, VPN an active network with
 *   `TRANSPORT_VPN` (says a VPN is up, never which app), battery saver
 *   `isPowerSaveMode` (API 21+), audio output enumerating output devices
 *   (API 23+). Hotspot state has no reliable public read, so false.
 * @property flashlightStrengthLevels number of intensity levels above
 *   off (levels 1..N for `turnOnTorchWithStrengthLevel`, API 33+), or
 *   null when intensity is not adjustable: older API, unknown maximum,
 *   or a maximum of 1, which is just on/off.
 */
data class QuickToggleCapability(
    val toggle: QuickToggle,
    val kind: QuickToggleCapabilityKind,
    val reason: QuickToggleReason,
    val settingsDestination: QuickToggleSettingsDestination? = null,
    val canReadState: Boolean = false,
    val flashlightStrengthLevels: Int? = null,
)

object QuickToggles {
    /** `CameraManager.setTorchMode` / `registerTorchCallback`. */
    const val API_TORCH: Int = 23

    /** `CameraManager.turnOnTorchWithStrengthLevel`, strength maximum. */
    const val API_TORCH_STRENGTH: Int = 33

    /** `Settings.System.canWrite`, `ACTION_MANAGE_WRITE_SETTINGS`. */
    const val API_WRITE_SETTINGS: Int = 23

    /** `Settings.ACTION_VPN_SETTINGS`. */
    const val API_VPN_SETTINGS: Int = 24

    /** `Settings.ACTION_BATTERY_SAVER_SETTINGS`. */
    const val API_BATTERY_SAVER_SETTINGS: Int = 22

    /** `PowerManager.isPowerSaveMode`. */
    const val API_POWER_SAVE_READ: Int = 21

    /** Classifies every toggle, in [QuickToggle] display order. */
    fun classify(environment: QuickToggleEnvironment): List<QuickToggleCapability> =
        QuickToggle.entries.map { classify(it, environment) }

    fun classify(
        toggle: QuickToggle,
        environment: QuickToggleEnvironment,
    ): QuickToggleCapability = when (toggle) {
        QuickToggle.Flashlight -> flashlight(environment)
        QuickToggle.AutoRotate -> autoRotate(environment)
        QuickToggle.Hotspot -> hotspot(environment)
        QuickToggle.Vpn -> vpn(environment)
        QuickToggle.BatterySaver -> batterySaver(environment)
        QuickToggle.AudioOutput -> audioOutput(environment)
    }

    private fun flashlight(environment: QuickToggleEnvironment): QuickToggleCapability {
        if (!environment.hasFlashUnit) {
            return QuickToggleCapability(
                toggle = QuickToggle.Flashlight,
                kind = QuickToggleCapabilityKind.Unavailable,
                reason = QuickToggleReason.NoFlashUnit,
            )
        }
        if (environment.sdkInt < API_TORCH) {
            return QuickToggleCapability(
                toggle = QuickToggle.Flashlight,
                kind = QuickToggleCapabilityKind.Unavailable,
                reason = QuickToggleReason.ApiLevelTooOld,
            )
        }
        val maxLevel = environment.flashStrengthMaxLevel
        val strengthLevels = if (
            environment.sdkInt >= API_TORCH_STRENGTH && maxLevel != null && maxLevel > 1
        ) {
            maxLevel
        } else {
            null
        }
        return QuickToggleCapability(
            toggle = QuickToggle.Flashlight,
            kind = QuickToggleCapabilityKind.DirectToggle,
            reason = QuickToggleReason.TorchApiAvailable,
            canReadState = true,
            flashlightStrengthLevels = strengthLevels,
        )
    }

    private fun autoRotate(environment: QuickToggleEnvironment): QuickToggleCapability {
        if (environment.sdkInt < API_WRITE_SETTINGS) {
            // Before API 23 the setting was writable with the normal
            // WRITE_SETTINGS permission; DastLauncher (minSdk 29) never
            // runs there, and this model does not claim that old path.
            return QuickToggleCapability(
                toggle = QuickToggle.AutoRotate,
                kind = QuickToggleCapabilityKind.SettingsShortcut,
                reason = QuickToggleReason.ApiLevelTooOld,
                settingsDestination = QuickToggleSettingsDestination.DisplaySettings,
                canReadState = true,
            )
        }
        return if (environment.canWriteSystemSettings) {
            QuickToggleCapability(
                toggle = QuickToggle.AutoRotate,
                kind = QuickToggleCapabilityKind.DirectToggle,
                reason = QuickToggleReason.WriteSettingsGranted,
                canReadState = true,
            )
        } else {
            QuickToggleCapability(
                toggle = QuickToggle.AutoRotate,
                kind = QuickToggleCapabilityKind.SettingsShortcut,
                reason = QuickToggleReason.WriteSettingsNotGranted,
                settingsDestination = QuickToggleSettingsDestination.ManageWriteSettings,
                canReadState = true,
            )
        }
    }

    private fun hotspot(environment: QuickToggleEnvironment): QuickToggleCapability =
        if (!environment.isHotspotSupported) {
            QuickToggleCapability(
                toggle = QuickToggle.Hotspot,
                kind = QuickToggleCapabilityKind.Unavailable,
                reason = QuickToggleReason.HotspotUnsupported,
            )
        } else {
            // Never DirectToggle at any API level for a regular app; see
            // QuickToggleReason.HotspotIsSystemControlled.
            QuickToggleCapability(
                toggle = QuickToggle.Hotspot,
                kind = QuickToggleCapabilityKind.SettingsShortcut,
                reason = QuickToggleReason.HotspotIsSystemControlled,
                settingsDestination = QuickToggleSettingsDestination.TetherSettings,
                canReadState = false,
            )
        }

    private fun vpn(environment: QuickToggleEnvironment): QuickToggleCapability =
        QuickToggleCapability(
            toggle = QuickToggle.Vpn,
            kind = QuickToggleCapabilityKind.SettingsShortcut,
            reason = QuickToggleReason.VpnIsSystemControlled,
            settingsDestination = if (environment.sdkInt >= API_VPN_SETTINGS) {
                QuickToggleSettingsDestination.VpnSettings
            } else {
                QuickToggleSettingsDestination.WirelessSettings
            },
            canReadState = true,
        )

    private fun batterySaver(environment: QuickToggleEnvironment): QuickToggleCapability =
        if (environment.sdkInt < API_BATTERY_SAVER_SETTINGS) {
            QuickToggleCapability(
                toggle = QuickToggle.BatterySaver,
                kind = QuickToggleCapabilityKind.Unavailable,
                reason = QuickToggleReason.ApiLevelTooOld,
                canReadState = environment.sdkInt >= API_POWER_SAVE_READ,
            )
        } else {
            QuickToggleCapability(
                toggle = QuickToggle.BatterySaver,
                kind = QuickToggleCapabilityKind.SettingsShortcut,
                reason = QuickToggleReason.BatterySaverIsSystemControlled,
                settingsDestination =
                QuickToggleSettingsDestination.BatterySaverSettings,
                canReadState = true,
            )
        }

    private fun audioOutput(environment: QuickToggleEnvironment): QuickToggleCapability =
        if (!environment.hasAlternativeAudioOutput) {
            QuickToggleCapability(
                toggle = QuickToggle.AudioOutput,
                kind = QuickToggleCapabilityKind.Unavailable,
                reason = QuickToggleReason.NoAlternativeAudioOutput,
                canReadState = true,
            )
        } else {
            QuickToggleCapability(
                toggle = QuickToggle.AudioOutput,
                kind = QuickToggleCapabilityKind.SettingsShortcut,
                reason = QuickToggleReason.AudioOutputIsSystemControlled,
                settingsDestination = QuickToggleSettingsDestination.SoundSettings,
                canReadState = true,
            )
        }
}
