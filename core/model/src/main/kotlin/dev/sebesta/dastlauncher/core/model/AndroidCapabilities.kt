package dev.sebesta.dastlauncher.core.model

/**
 * Pure, deterministic description of which Android platform behaviours *can*
 * apply on a device, derived only from the device SDK level, the app's target
 * SDK level, and the display's smallest width.
 *
 * This is a capability model, not a product decision: `true` means the
 * platform supports (or enforces) the behaviour, not that DastLauncher should
 * use it. Adoption decisions live in DESIGN.md (queue point 6). Callers in the
 * Android layer supply `Build.VERSION.SDK_INT`, the manifest target SDK, and
 * `Configuration.smallestScreenWidthDp`; this file deliberately has no Android
 * imports so it is unit-testable on the JVM and reusable from any module.
 *
 * Caveats that an integer SDK level cannot express, and which callers must
 * therefore still check at runtime:
 *  - AppFunctions can also exist on SDK 34+ devices carrying the App Function
 *    extension library; only `AppFunctionManager.getInstance(...) != null`
 *    (in Android code) settles that. [supportsAppFunctions] is the
 *    guaranteed-from-SDK answer, not an exhaustive one.
 *  - Automatic themed icons arrived in Android 16 QPR2 (a minor-SDK release),
 *    so SDK 36 alone cannot prove them; hence
 *    [automaticThemedIconsPossible], not "present".
 *  - 16 KB page size is a device configuration, not an SDK level:
 *    [platformSupports16KbPageSizeDevices] says the platform can run such
 *    devices, never that this device or this APK is 16 KB aligned.
 */
public data class AndroidCapabilities(
    /** Device SDK level the capabilities were derived from. */
    public val sdkInt: Int,
    /** App target SDK level the capabilities were derived from. */
    public val targetSdkInt: Int,
    /** Display smallest width in dp the capabilities were derived from. */
    public val smallestWidthDp: Int,
    /** Device meets DastLauncher's minimum SDK (29). Below this the app does not install. */
    public val isAtOrAboveMinSdk: Boolean,
    /** Conversation notification bubbles are a supported platform feature (Android 11 / API 30+). */
    public val supportsConversationBubbles: Boolean,
    /** AppFunctions are guaranteed by SDK level (Android 16 / API 36+); see class caveat for 34–35. */
    public val supportsAppFunctions: Boolean,
    /** Live Update (promoted ongoing) notifications exist (Android 16 / API 36+). */
    public val supportsLiveUpdates: Boolean,
    /** Notification MetricStyle exists (Android 17 / API 37+). */
    public val supportsMetricStyle: Boolean,
    /**
     * Predictive-back progress callbacks exist (Android 14 / API 34+ platform
     * `OnBackAnimationCallback`; AndroidX progress APIs build on this).
     */
    public val supportsPredictiveBackProgress: Boolean,
    /**
     * Predictive-back system animations are on by default without the
     * `android:enableOnBackInvokedCallback` opt-in: device and target both
     * Android 16 / API 36+. On older combinations the manifest opt-in decides,
     * which this model cannot see.
     */
    public val predictiveBackEnabledByDefault: Boolean,
    /** Adaptive icons may carry a `<monochrome>` themed layer (Android 13 / API 33+). */
    public val supportsThemedIconMonochromeLayer: Boolean,
    /**
     * The system *may* auto-theme icons that lack a monochrome layer
     * (Android 16 QPR2+). SDK 36 is necessary but not sufficient; see class caveat.
     */
    public val automaticThemedIconsPossible: Boolean,
    /** Display smallest width is at least 600dp (tablet / inner foldable / desktop windowing class). */
    public val isLargeScreen: Boolean,
    /**
     * Orientation, resizability, and aspect-ratio restrictions are ignored:
     * large screen, device and target both Android 16 / API 36+.
     */
    public val orientationRestrictionsIgnoredOnLargeScreen: Boolean,
    /**
     * The temporary large-screen resizability opt-out
     * (`PROPERTY_COMPAT_ALLOW_RESTRICTED_RESIZABILITY`) can still take effect.
     * It exists for target 36 and is removed for target 37+, so with
     * DastLauncher's target 37 this is always false.
     */
    public val largeScreenResizabilityOptOutAvailable: Boolean,
    /** Edge-to-edge is enforced: device and target both Android 15 / API 35+. */
    public val edgeToEdgeEnforced: Boolean,
    /**
     * `windowOptOutEdgeToEdgeEnforcement` can still take effect. It only works
     * on an Android 15 device; on Android 16+ it is deprecated and disabled
     * for apps targeting 36+. False whenever edge-to-edge is not enforced.
     */
    public val edgeToEdgeOptOutEffective: Boolean,
    /** Platform can run 16 KB page-size devices (Android 15 / API 35+); see class caveat. */
    public val platformSupports16KbPageSizeDevices: Boolean,
    /**
     * RemoteViews may use the API 31 additions: stateful widgets
     * (CheckBox, RadioButton, RadioGroup, Switch), responsive/exact layouts,
     * and simplified collections (Android 12 / API 31+).
     */
    public val supportsRemoteViewsApi31Additions: Boolean,
) {
    public companion object {
        /** DastLauncher minimum SDK. */
        public const val MIN_SDK: Int = 29

        /** DastLauncher target SDK at the time of writing; default for [from]. */
        public const val DEFAULT_TARGET_SDK: Int = 37

        /** Smallest-width threshold (dp) that defines a large screen. */
        public const val LARGE_SCREEN_SMALLEST_WIDTH_DP: Int = 600

        /**
         * Derives capabilities from raw platform values.
         *
         * @param sdkInt device SDK level (`Build.VERSION.SDK_INT` in Android code)
         * @param smallestWidthDp display smallest width in dp
         *   (`Configuration.smallestScreenWidthDp` in Android code)
         * @param targetSdkInt app target SDK level; defaults to DastLauncher's
         *   current target so most call sites only pass device values
         */
        public fun from(
            sdkInt: Int,
            smallestWidthDp: Int,
            targetSdkInt: Int = DEFAULT_TARGET_SDK,
        ): AndroidCapabilities {
            require(sdkInt >= 0) { "sdkInt must not be negative: $sdkInt" }
            require(targetSdkInt >= 0) { "targetSdkInt must not be negative: $targetSdkInt" }
            require(smallestWidthDp >= 0) { "smallestWidthDp must not be negative: $smallestWidthDp" }

            val isLargeScreen = smallestWidthDp >= LARGE_SCREEN_SMALLEST_WIDTH_DP
            val edgeToEdgeEnforced = sdkInt >= 35 && targetSdkInt >= 35

            return AndroidCapabilities(
                sdkInt = sdkInt,
                targetSdkInt = targetSdkInt,
                smallestWidthDp = smallestWidthDp,
                isAtOrAboveMinSdk = sdkInt >= MIN_SDK,
                supportsConversationBubbles = sdkInt >= 30,
                supportsAppFunctions = sdkInt >= 36,
                supportsLiveUpdates = sdkInt >= 36,
                supportsMetricStyle = sdkInt >= 37,
                supportsPredictiveBackProgress = sdkInt >= 34,
                predictiveBackEnabledByDefault = sdkInt >= 36 && targetSdkInt >= 36,
                supportsThemedIconMonochromeLayer = sdkInt >= 33,
                automaticThemedIconsPossible = sdkInt >= 36,
                isLargeScreen = isLargeScreen,
                orientationRestrictionsIgnoredOnLargeScreen =
                isLargeScreen && sdkInt >= 36 && targetSdkInt >= 36,
                largeScreenResizabilityOptOutAvailable =
                isLargeScreen && sdkInt >= 36 && targetSdkInt == 36,
                edgeToEdgeEnforced = edgeToEdgeEnforced,
                edgeToEdgeOptOutEffective = edgeToEdgeEnforced && sdkInt == 35,
                platformSupports16KbPageSizeDevices = sdkInt >= 35,
                supportsRemoteViewsApi31Additions = sdkInt >= 31,
            )
        }
    }
}
