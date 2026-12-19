package dev.sebesta.dastlauncher.core.model

enum class QuickToggle {
    Flashlight,
    AutoRotate,
    Hotspot,
    Vpn,
    BatterySaver,
    AudioOutput,
}

enum class QuickToggleCapabilityKind {
    DirectToggle,

    SettingsShortcut,

    Unavailable,
}

enum class QuickToggleSettingsDestination {
    ManageWriteSettings,

    TetherSettings,

    VpnSettings,

    WirelessSettings,

    BatterySaverSettings,

    SoundSettings,

    DisplaySettings,
}

enum class QuickToggleReason {
    TorchApiAvailable,

    NoFlashUnit,

    ApiLevelTooOld,

    WriteSettingsGranted,

    WriteSettingsNotGranted,

    HotspotIsSystemControlled,

    HotspotUnsupported,

    VpnIsSystemControlled,

    BatterySaverIsSystemControlled,

    AudioOutputIsSystemControlled,

    NoAlternativeAudioOutput,
}

data class QuickToggleEnvironment(
    val sdkInt: Int,
    val hasFlashUnit: Boolean = false,
    val flashStrengthMaxLevel: Int? = null,
    val canWriteSystemSettings: Boolean = false,
    val isHotspotSupported: Boolean = false,
    val hasAlternativeAudioOutput: Boolean = false,
)

data class QuickToggleCapability(
    val toggle: QuickToggle,
    val kind: QuickToggleCapabilityKind,
    val reason: QuickToggleReason,
    val settingsDestination: QuickToggleSettingsDestination? = null,
    val canReadState: Boolean = false,
    val flashlightStrengthLevels: Int? = null,
)

object QuickToggles {
    const val API_TORCH: Int = 23

    const val API_TORCH_STRENGTH: Int = 33

    const val API_WRITE_SETTINGS: Int = 23

    const val API_VPN_SETTINGS: Int = 24

    const val API_BATTERY_SAVER_SETTINGS: Int = 22

    const val API_POWER_SAVE_READ: Int = 21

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
