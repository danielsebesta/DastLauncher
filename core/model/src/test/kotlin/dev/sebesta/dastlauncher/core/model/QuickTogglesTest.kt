package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuickTogglesTest {
    private fun env(
        sdkInt: Int = 35,
        hasFlashUnit: Boolean = true,
        flashStrengthMaxLevel: Int? = null,
        canWrite: Boolean = false,
        hotspot: Boolean = true,
        altAudio: Boolean = true,
    ) = QuickToggleEnvironment(
        sdkInt = sdkInt,
        hasFlashUnit = hasFlashUnit,
        flashStrengthMaxLevel = flashStrengthMaxLevel,
        canWriteSystemSettings = canWrite,
        isHotspotSupported = hotspot,
        hasAlternativeAudioOutput = altAudio,
    )

    private fun capability(
        toggle: QuickToggle,
        environment: QuickToggleEnvironment,
    ) = QuickToggles.classify(toggle, environment)

    @Test
    fun classifyReturnsAllTogglesInDisplayOrder() {
        val all = QuickToggles.classify(env())
        assertEquals(QuickToggle.entries, all.map { it.toggle })
        assertEquals(6, all.size)
    }

    @Test
    fun flashlightIsDirectFromApi23WithFlashUnit() {
        val at29 = capability(QuickToggle.Flashlight, env(sdkInt = 29))
        assertEquals(QuickToggleCapabilityKind.DirectToggle, at29.kind)
        assertEquals(QuickToggleReason.TorchApiAvailable, at29.reason)
        assertTrue(at29.canReadState)
        assertNull(at29.settingsDestination)
        assertEquals(
            QuickToggleCapabilityKind.DirectToggle,
            capability(QuickToggle.Flashlight, env(sdkInt = 23)).kind,
        )
    }

    @Test
    fun flashlightUnavailableWithoutFlashOrBelowApi23() {
        val noFlash = capability(QuickToggle.Flashlight, env(hasFlashUnit = false))
        assertEquals(QuickToggleCapabilityKind.Unavailable, noFlash.kind)
        assertEquals(QuickToggleReason.NoFlashUnit, noFlash.reason)
        val old = capability(QuickToggle.Flashlight, env(sdkInt = 22))
        assertEquals(QuickToggleCapabilityKind.Unavailable, old.kind)
        assertEquals(QuickToggleReason.ApiLevelTooOld, old.reason)
    }

    @Test
    fun flashlightStrengthLevelsOnlyFromApi33AndAboveOne() {
        assertEquals(
            5,
            capability(
                QuickToggle.Flashlight,
                env(sdkInt = 33, flashStrengthMaxLevel = 5),
            ).flashlightStrengthLevels,
        )
        // Below API 33 the strength API does not exist, whatever the flag says.
        assertNull(
            capability(
                QuickToggle.Flashlight,
                env(sdkInt = 32, flashStrengthMaxLevel = 5),
            ).flashlightStrengthLevels,
        )
        // A maximum of 1 is just on/off; unknown maximum claims nothing.
        assertNull(
            capability(
                QuickToggle.Flashlight,
                env(sdkInt = 35, flashStrengthMaxLevel = 1),
            ).flashlightStrengthLevels,
        )
        assertNull(capability(QuickToggle.Flashlight, env(sdkInt = 35)).flashlightStrengthLevels)
    }

    @Test
    fun autoRotateNeedsWriteSettingsGrant() {
        val granted = capability(QuickToggle.AutoRotate, env(canWrite = true))
        assertEquals(QuickToggleCapabilityKind.DirectToggle, granted.kind)
        assertEquals(QuickToggleReason.WriteSettingsGranted, granted.reason)

        val notGranted = capability(QuickToggle.AutoRotate, env(canWrite = false))
        assertEquals(QuickToggleCapabilityKind.SettingsShortcut, notGranted.kind)
        assertEquals(QuickToggleReason.WriteSettingsNotGranted, notGranted.reason)
        assertEquals(
            QuickToggleSettingsDestination.ManageWriteSettings,
            notGranted.settingsDestination,
        )
        assertTrue(notGranted.canReadState)
    }

    @Test
    fun hotspotIsNeverADirectToggle() {
        for (sdk in listOf(26, 29, 31, 33, 35, 36, 37)) {
            val c = capability(QuickToggle.Hotspot, env(sdkInt = sdk))
            assertEquals("sdk $sdk", QuickToggleCapabilityKind.SettingsShortcut, c.kind)
            assertEquals(QuickToggleReason.HotspotIsSystemControlled, c.reason)
            assertEquals(QuickToggleSettingsDestination.TetherSettings, c.settingsDestination)
            assertFalse(c.canReadState)
        }
        val unsupported = capability(QuickToggle.Hotspot, env(hotspot = false))
        assertEquals(QuickToggleCapabilityKind.Unavailable, unsupported.kind)
        assertEquals(QuickToggleReason.HotspotUnsupported, unsupported.reason)
    }

    @Test
    fun vpnIsAlwaysASettingsShortcut() {
        for (sdk in listOf(29, 35, 37)) {
            val c = capability(QuickToggle.Vpn, env(sdkInt = sdk))
            assertEquals(QuickToggleCapabilityKind.SettingsShortcut, c.kind)
            assertEquals(QuickToggleReason.VpnIsSystemControlled, c.reason)
            assertEquals(QuickToggleSettingsDestination.VpnSettings, c.settingsDestination)
        }
        // ACTION_VPN_SETTINGS exists only from API 24.
        assertEquals(
            QuickToggleSettingsDestination.WirelessSettings,
            capability(QuickToggle.Vpn, env(sdkInt = 23)).settingsDestination,
        )
    }

    @Test
    fun batterySaverIsShortcutWithReadableState() {
        val c = capability(QuickToggle.BatterySaver, env(sdkInt = 29))
        assertEquals(QuickToggleCapabilityKind.SettingsShortcut, c.kind)
        assertEquals(QuickToggleReason.BatterySaverIsSystemControlled, c.reason)
        assertEquals(
            QuickToggleSettingsDestination.BatterySaverSettings,
            c.settingsDestination,
        )
        assertTrue(c.canReadState)
        val old = capability(QuickToggle.BatterySaver, env(sdkInt = 21))
        assertEquals(QuickToggleCapabilityKind.Unavailable, old.kind)
        assertTrue(old.canReadState)
    }

    @Test
    fun audioOutputIsShortcutOnlyWithAlternativeDevice() {
        val c = capability(QuickToggle.AudioOutput, env(sdkInt = 35, altAudio = true))
        assertEquals(QuickToggleCapabilityKind.SettingsShortcut, c.kind)
        assertEquals(QuickToggleReason.AudioOutputIsSystemControlled, c.reason)
        assertEquals(QuickToggleSettingsDestination.SoundSettings, c.settingsDestination)

        val single = capability(QuickToggle.AudioOutput, env(altAudio = false))
        assertEquals(QuickToggleCapabilityKind.Unavailable, single.kind)
        assertEquals(QuickToggleReason.NoAlternativeAudioOutput, single.reason)
    }

    @Test
    fun conservativeDefaultsClaimNoDirectToggleExceptFlashlightHardware() {
        // Only sdkInt known: no flash, no grant, no hotspot, one output.
        val all = QuickToggles.classify(QuickToggleEnvironment(sdkInt = 35))
        assertTrue(all.none { it.kind == QuickToggleCapabilityKind.DirectToggle })
        assertEquals(
            QuickToggleCapabilityKind.Unavailable,
            all.first { it.toggle == QuickToggle.Flashlight }.kind,
        )
    }

    @Test
    fun settingsDestinationSetExactlyForShortcuts() {
        val environments = listOf(
            env(sdkInt = 22),
            env(sdkInt = 29, canWrite = true),
            env(sdkInt = 35, hasFlashUnit = false, hotspot = false, altAudio = false),
            QuickToggleEnvironment(sdkInt = 35),
        )
        for (environment in environments) {
            for (c in QuickToggles.classify(environment)) {
                assertEquals(
                    "${c.toggle} sdk ${environment.sdkInt}",
                    c.kind == QuickToggleCapabilityKind.SettingsShortcut,
                    c.settingsDestination != null,
                )
            }
        }
    }
}
